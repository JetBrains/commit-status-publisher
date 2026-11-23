package jetbrains.buildServer.commitPublisher.processor;

import jetbrains.buildServer.commitPublisher.CommitStatusPublisherFeature;
import jetbrains.buildServer.commitPublisher.Constants;
import jetbrains.buildServer.commitPublisher.processor.strategy.BuildOwnerSupplier;
import jetbrains.buildServer.favoriteBuilds.FavoriteBuildsManager;
import jetbrains.buildServer.favoriteBuilds.FavoriteBuildsManagerImpl;
import jetbrains.buildServer.parameters.ParametersProvider;
import jetbrains.buildServer.serverSide.*;
import jetbrains.buildServer.serverSide.impl.BaseServerTestCase;
import jetbrains.buildServer.serverSide.impl.DummyBuild;
import jetbrains.buildServer.users.PropertyKey;
import jetbrains.buildServer.users.SUser;
import jetbrains.buildServer.users.SimplePropertyKey;
import org.jetbrains.annotations.NotNull;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.BDDAssertions.then;
import static org.mockito.Mockito.*;

@Test
public class DefaultFavoriteBuildProcessorTest extends BaseServerTestCase {
  private SUser myTrueUser;
  private SUser myFalseUser;
  private SBuild mySupportedBuild;
  private BuildOwnerSupplier myBuildOwnerSupplier;
  private DefaultFavoriteBuildProcessor myFavoriteBuildProcessor;
  private BuildPromotionEx myBuildPromotion;

  @Override
  @BeforeMethod
  protected void setUp() throws Exception {
    super.setUp();

    final String username = "test";
    myTrueUser = Mockito.mock(SUser.class);
    myFalseUser = Mockito.mock(SUser.class);
    final PropertyKey userMarkImportantBuildProperty = new SimplePropertyKey(Constants.USER_AUTO_FAVORITE_IMPORTANT_BUILDS_PROPERTY);
    when(myTrueUser.getBooleanProperty(userMarkImportantBuildProperty)).thenReturn(true);
    when(myFalseUser.getBooleanProperty(Mockito.any())).thenReturn(false);

    // Parameters provider
    mySupportedBuild = Mockito.mock(SBuild.class);
    myBuildPromotion = Mockito.mock(BuildPromotionEx.class);
    final ParametersProvider parametersProvider = Mockito.mock(ParametersProvider.class);
    when(mySupportedBuild.getParametersProvider()).thenReturn(parametersProvider);
    when(mySupportedBuild.getParametersProvider().get(Constants.BUILD_PULL_REQUEST_AUTHOR_PARAMETER)).thenReturn(username);
    when(mySupportedBuild.getBuildFeaturesOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(Collections.singletonList(Mockito.mock(SBuildFeatureDescriptor.class)));
    when(mySupportedBuild.isFinished()).thenReturn(false);
    // Build Promotion Info
    when(mySupportedBuild.getBuildPromotion()).thenReturn(myBuildPromotion);
    when(myBuildPromotion.getTagDatas()).thenReturn(Collections.emptyList());
    when(myBuildPromotion.getBuildFeaturesOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(Collections.singletonList(Mockito.mock(SBuildFeatureDescriptor.class)));

    when(mySupportedBuild.getBuildPromotion()).thenReturn(myBuildPromotion);

    myBuildOwnerSupplier = Mockito.mock(BuildOwnerSupplier.class);
    when(myBuildOwnerSupplier.supplyFrom(mySupportedBuild)).thenReturn(new HashSet<>(Collections.singletonList(myTrueUser)));

    myFavoriteBuildProcessor = new DefaultFavoriteBuildProcessor();
  }

  public void should_not_mark_if_teamcity_property_is_disabled() {
    doAnswer(invocation -> null).when(myBuildPromotion).traverseDependedOnMe(Mockito.any());
    when(myBuildPromotion.hasBuildFeatureOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(true);
    when(myBuildPromotion.getRealOrDummyBuild()).thenReturn(mySupportedBuild);
    setInternalProperty(Constants.AUTO_FAVORITE_IMPORTANT_BUILDS_ENABLED, false);
    assertFalse(myFavoriteBuildProcessor.markAsFavorite(mySupportedBuild.getBuildPromotion(), myBuildOwnerSupplier));
    Mockito.verify(myBuildPromotion, Mockito.never()).addTagDatas(Mockito.any());
  }

  public void should_not_mark_build_without_cps_build_feature_enabled() {
    final SBuild buildWithoutCPS= Mockito.mock(SBuild.class);
    final BuildPromotion buildPromotion = Mockito.mock(BuildPromotion.class);
    when(buildWithoutCPS.isFinished()).thenReturn(false);
    when(buildPromotion.getBuildFeaturesOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(Collections.emptyList());
    when(buildWithoutCPS.getBuildPromotion()).thenReturn(buildPromotion);
    assertFalse(myFavoriteBuildProcessor.markAsFavorite(buildWithoutCPS.getBuildPromotion(), myBuildOwnerSupplier));
  }

  public void should_mark_build_for_pull_request_author_when_another_user_already_has_it_as_favorite() {
    final BuildPromotionEx buildPromotion = createPromotionWithCommitStatusPublisher();
    final SUser approver = createUser("approver");
    final SUser author = createOptedInPullRequestAuthor();
    buildPromotion.setPrivateTags(Arrays.asList(FavoriteBuildsManager.FAVORITE_BUILD_TAG, "approval"), approver);

    assertTrue(myFavoriteBuildProcessor.markAsFavorite(buildPromotion, myBuildOwnerSupplier));

    then(buildPromotion.getPrivateTags(author)).containsExactlyInAnyOrder(FavoriteBuildsManager.FAVORITE_BUILD_TAG, Constants.PULL_REQUEST_TAG_LABEL);
    then(buildPromotion.getPrivateTags(approver)).containsExactlyInAnyOrder(FavoriteBuildsManager.FAVORITE_BUILD_TAG, "approval");
  }

  public void should_keep_other_private_tags_of_pull_request_author() {
    final BuildPromotionEx buildPromotion = createPromotionWithCommitStatusPublisher();
    final SUser author = createOptedInPullRequestAuthor();
    buildPromotion.setPrivateTags(Collections.singletonList("my-tag"), author);

    assertTrue(myFavoriteBuildProcessor.markAsFavorite(buildPromotion, myBuildOwnerSupplier));

    then(buildPromotion.getPrivateTags(author)).containsExactlyInAnyOrder("my-tag", FavoriteBuildsManager.FAVORITE_BUILD_TAG, Constants.PULL_REQUEST_TAG_LABEL);
  }

  public void should_not_add_favorite_back_after_author_removed_favorite_added_by_another_feature() {
    final BuildPromotionEx buildPromotion = createPromotionWithCommitStatusPublisher();
    final SUser author = createOptedInPullRequestAuthor();
    // e.g. the author re-ran the build with "Builds I trigger" on: the build is starred at queue time, before the QUEUED event
    buildPromotion.setPrivateTags(Collections.singletonList(FavoriteBuildsManager.FAVORITE_BUILD_TAG), author);

    assertTrue(myFavoriteBuildProcessor.markAsFavorite(buildPromotion, myBuildOwnerSupplier));
    then(buildPromotion.getPrivateTags(author)).containsExactlyInAnyOrder(FavoriteBuildsManager.FAVORITE_BUILD_TAG, Constants.PULL_REQUEST_TAG_LABEL);

    // un-starring removes the favorite tag only, the way FavoriteBuildsManagerImpl.unTagBuild does
    myFixture.getTagsManager().removeTagDatas(buildPromotion, Collections.singleton(TagData.createPrivateTag(FavoriteBuildsManager.FAVORITE_BUILD_TAG, author)));

    assertFalse(myFavoriteBuildProcessor.markAsFavorite(buildPromotion, myBuildOwnerSupplier));
    then(buildPromotion.getPrivateTags(author)).containsExactly(Constants.PULL_REQUEST_TAG_LABEL);
  }

  public void should_not_add_favorite_back_after_pull_request_author_removed_it() {
    final BuildPromotionEx buildPromotion = createPromotionWithCommitStatusPublisher();
    final SUser author = createOptedInPullRequestAuthor();
    assertTrue(myFavoriteBuildProcessor.markAsFavorite(buildPromotion, myBuildOwnerSupplier));
    buildPromotion.setPrivateTags(Collections.singletonList(Constants.PULL_REQUEST_TAG_LABEL), author);

    assertFalse(myFavoriteBuildProcessor.markAsFavorite(buildPromotion, myBuildOwnerSupplier));

    then(buildPromotion.getPrivateTags(author)).containsExactly(Constants.PULL_REQUEST_TAG_LABEL);
  }

  @NotNull
  private BuildPromotionEx createPromotionWithCommitStatusPublisher() {
    final BuildTypeEx buildType = registerBuildType("bt1", "pj1");
    buildType.addBuildFeature(myFixture.getBuildFeatureDescriptorFactory().createNewBuildFeature(CommitStatusPublisherFeature.TYPE, Collections.emptyMap()));
    return buildType.createBuildPromotion();
  }

  @NotNull
  private SUser createOptedInPullRequestAuthor() {
    final SUser author = createUser("author");
    author.setUserProperty(Constants.USER_AUTO_FAVORITE_PROPERTY, Boolean.TRUE.toString());
    when(myBuildOwnerSupplier.supplyFrom(Mockito.any())).thenReturn(Collections.singleton(author));
    return author;
  }

  public void should_not_mark_build_with_one_of_its_dependent_builds_have_cps_build_feature_enabled() {
    final SBuild notSupportedBuild = Mockito.mock(SBuild.class);
    final BuildPromotionEx buildPromotion = Mockito.mock(BuildPromotionEx.class);
    when(notSupportedBuild.isFinished()).thenReturn(false);
    when(buildPromotion.getBuildFeaturesOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(Collections.singletonList(Mockito.mock(SBuildFeatureDescriptor.class)));
    when(buildPromotion.hasBuildFeatureOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(true);
    when(buildPromotion.getTagDatas()).thenReturn(Collections.emptyList());
    when(buildPromotion.getRealOrDummyBuild()).thenReturn(notSupportedBuild);
    when(myBuildOwnerSupplier.supplyFrom(notSupportedBuild)).thenReturn(Collections.singleton(myTrueUser));
    doAnswer(invocation -> {
      final DependencyConsumer<BuildPromotionEx> buildPromotionExDependencyConsumer = invocation.getArgument(0);
      final BuildPromotionEx innerBuildPromotionEx = Mockito.mock(BuildPromotionEx.class);
      when(innerBuildPromotionEx.getBuildFeaturesOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(Collections.singletonList(Mockito.mock(SBuildFeatureDescriptor.class)));
      when(innerBuildPromotionEx.hasBuildFeatureOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(true);
      assertEquals(DependencyConsumer.Result.STOP,  buildPromotionExDependencyConsumer.consume(innerBuildPromotionEx));
      return null;
    }).when(buildPromotion).traverseDependedOnMe(Mockito.any());
    when(notSupportedBuild.getBuildPromotion()).thenReturn(buildPromotion);
    assertFalse(myFavoriteBuildProcessor.markAsFavorite(notSupportedBuild.getBuildPromotion(), myBuildOwnerSupplier));
    Mockito.verify(buildPromotion).traverseDependedOnMe(Mockito.any());
    Mockito.verify(buildPromotion, Mockito.never()).addTagDatas(Mockito.any());
  }

  public void should_not_walk_dependent_builds_when_no_user_opted_in() {
    when(myBuildPromotion.hasBuildFeatureOfType(CommitStatusPublisherFeature.TYPE)).thenReturn(true);
    when(myBuildPromotion.getRealOrDummyBuild()).thenReturn(mySupportedBuild);
    when(myBuildOwnerSupplier.supplyFrom(mySupportedBuild)).thenReturn(Collections.singleton(myFalseUser));
    assertFalse(myFavoriteBuildProcessor.markAsFavorite(myBuildPromotion, myBuildOwnerSupplier));
    Mockito.verify(myBuildPromotion, Mockito.never()).traverseDependedOnMe(Mockito.any());
  }

  public void should_mark_when_build_is_running_has_cps_feature_enabled_is_not_marked_as_favorite_no_dependent_builds_have_cps_enabled_and_teamcity_property_is_enabled() {
    final BuildTypeEx buildType = registerBuildType("bt1", "pj1");
    final BuildPromotionEx buildPromotion = buildType.createBuildPromotion();
    final SBuildFeatureDescriptor commitStatusPublisherFeature = myFixture.getBuildFeatureDescriptorFactory().createNewBuildFeature(CommitStatusPublisherFeature.TYPE, Collections.emptyMap());
    final DummyBuild dummyBuild = myFixture.getBuildFactory().createDummyBuild(buildPromotion);
    final SUser user = createUser("matteo");
    final FavoriteBuildsManager favoriteBuildsManager = myFixture.getSingletonService(FavoriteBuildsManagerImpl.class);
    final Set<String> tagLabels = new HashSet<>(Arrays.asList(Constants.PULL_REQUEST_TAG_LABEL, FavoriteBuildsManager.FAVORITE_BUILD_TAG));

    user.setUserProperty(Constants.USER_AUTO_FAVORITE_PROPERTY, Boolean.TRUE.toString());

    buildType.addBuildFeature(commitStatusPublisherFeature);
    when(myBuildOwnerSupplier.supplyFrom(dummyBuild)).thenReturn(Collections.singleton(user));
    assertTrue(myFavoriteBuildProcessor.markAsFavorite(dummyBuild.getBuildPromotion(), myBuildOwnerSupplier));
    assertFalse(buildPromotion.getTagDatas().isEmpty());
    assertTrue(tagLabels.containsAll(buildPromotion.getPrivateTags(user)));
    assertEquals(Collections.singleton(user.getId()), favoriteBuildsManager.getFavoriteOwners(buildPromotion));
  }

  public void should_return_false_if_no_users_are_provided_or_checkbox_is_false() {
    doAnswer(invocation -> null).when(myBuildPromotion).traverseDependedOnMe(Mockito.any());
    when(myBuildOwnerSupplier.supplyFrom(Mockito.any())).thenReturn(new HashSet<>(Collections.singletonList(myFalseUser)));
    assertFalse(myFavoriteBuildProcessor.markAsFavorite(mySupportedBuild.getBuildPromotion(), myBuildOwnerSupplier));
    when(myBuildOwnerSupplier.supplyFrom(Mockito.any())).thenReturn(Collections.emptySet());
    assertFalse(myFavoriteBuildProcessor.markAsFavorite(mySupportedBuild.getBuildPromotion(), myBuildOwnerSupplier));
  }
}
