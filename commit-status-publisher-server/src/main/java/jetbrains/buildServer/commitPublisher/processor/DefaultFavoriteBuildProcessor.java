package jetbrains.buildServer.commitPublisher.processor;

import jetbrains.buildServer.commitPublisher.CommitStatusPublisherFeature;
import jetbrains.buildServer.commitPublisher.Constants;
import jetbrains.buildServer.commitPublisher.processor.strategy.BuildOwnerSupplier;
import jetbrains.buildServer.favoriteBuilds.FavoriteBuildsManager;
import jetbrains.buildServer.serverSide.*;
import jetbrains.buildServer.users.SUser;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

public class DefaultFavoriteBuildProcessor implements FavoriteBuildProcessor{
  private static final List<String> TAGS_TO_ADD = Arrays.asList(FavoriteBuildsManager.FAVORITE_BUILD_TAG, Constants.PULL_REQUEST_TAG_LABEL);

  public DefaultFavoriteBuildProcessor() {}

  private boolean shouldMarkAsFavorite(@NotNull final SUser user) {
    return user.getBooleanProperty(Constants.USER_AUTO_FAVORITE_PROPERTY);
  }

  @Override
  public boolean markAsFavorite(@NotNull final BuildPromotion buildPromotion, @NotNull final BuildOwnerSupplier buildOwnerSupplier) {
    if (!isAutoFavoriteEnabled() || !isSupported(buildPromotion)) {
      return false;
    }

    final BuildPromotionEx buildPromotionEx = (BuildPromotionEx)buildPromotion;
    final Set<SUser> users = buildOwnerSupplier.supplyFrom(buildPromotionEx.getRealOrDummyBuild()).stream()
                                               .filter(this::shouldMarkAsFavorite)
                                               .filter(user -> !isAlreadyTaggedFor(buildPromotion, user))
                                               .collect(Collectors.toSet());
    // Checked last, since it walks the dependency graph: with nobody to mark the build for, the walk is not needed.
    if (users.isEmpty() || isCommitStatusPublisherFeatureEnabledInDependentBuilds(buildPromotionEx)) {
      return false;
    }
    addTagsToBuild(buildPromotion, users);
    return true;
  }

  private void addTagsToBuild(@NotNull final BuildPromotion buildPromotion, @NotNull final Set<SUser> users) {
    final Set<TagData> tags = new HashSet<>();
    for (final SUser user : users) {
      tags.addAll(TagData.createPrivateTags(user, TAGS_TO_ADD.toArray(new String[0])));
    }
    buildPromotion.addTagDatas(tags);
  }

  private boolean isSupported(@NotNull final BuildPromotion buildPromotion) {
    return buildPromotion instanceof BuildPromotionEx && hasCommitStatusPublisherFeature(buildPromotion);
  }

  private boolean isAutoFavoriteEnabled() {
    return TeamCityProperties.getBooleanOrTrue(Constants.AUTO_FAVORITE_IMPORTANT_BUILDS_ENABLED);
  }

  /**
   * The pull request tag marks a user for whom an earlier event has already processed the build. Such a user is skipped:
   * they may have removed the favorite on purpose, and a later event must not add it back. A favorite alone does not skip
   * the user, since another feature may have added it, and only the pull request tag survives removing the favorite.
   */
  private boolean isAlreadyTaggedFor(@NotNull final BuildPromotion buildPromotion, @NotNull final SUser user) {
    return buildPromotion.getPrivateTags(user).contains(Constants.PULL_REQUEST_TAG_LABEL);
  }

  private boolean hasCommitStatusPublisherFeature(@NotNull final BuildPromotion buildPromotion) {
    return buildPromotion.hasBuildFeatureOfType(CommitStatusPublisherFeature.TYPE);
  }

  /**
   * If a commit status publisher build feature is enabled in one of the dependent builds, only the top build of the chain is marked.
   */
  private boolean isCommitStatusPublisherFeatureEnabledInDependentBuilds(@NotNull final BuildPromotionEx buildPromotion) {
    final AtomicBoolean isCommitStatusPublisherFeatureUsedByDependents = new AtomicBoolean(false);
    buildPromotion.traverseDependedOnMe(dependent -> {
      if (hasCommitStatusPublisherFeature(dependent)) {
        isCommitStatusPublisherFeatureUsedByDependents.set(true);
        return DependencyConsumer.Result.STOP;
      }
      return DependencyConsumer.Result.CONTINUE;
    });
    return isCommitStatusPublisherFeatureUsedByDependents.get();
  }
}
