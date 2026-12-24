package jetbrains.buildServer.commitPublisher.bitbucketCloud;

import jetbrains.buildServer.commitPublisher.CommitStatusPublisherSettings;
import jetbrains.buildServer.commitPublisher.Constants;
import jetbrains.buildServer.commitPublisher.configuration.CommitStatusPublisherFeatureBuilder;
import jetbrains.buildServer.commitPublisher.configuration.CommitStatusPublisherFeatureBuilderFactory;
import org.jetbrains.annotations.NotNull;

/**
 * A builder for commit status publisher feature settings for Bitbucket Cloud.
 *
 * @see CommitStatusPublisherFeatureBuilderFactory#createForBitbucketCloud()
 * @since 2025.07
 */
public class BitbucketCloudCommitStatusPublisherFeatureBuilder extends CommitStatusPublisherFeatureBuilder {

  public BitbucketCloudCommitStatusPublisherFeatureBuilder(@NotNull CommitStatusPublisherSettings settings) {
    super(settings);
  }

  @NotNull
  @Override
  public BitbucketCloudCommitStatusPublisherFeatureBuilder withPassword(@NotNull String username, @NotNull String password) {
    clearAuthParameters();
    putParameter(authTypeParameterName(), Constants.PASSWORD);
    putParameter(Constants.BITBUCKET_CLOUD_USERNAME, username);
    putParameter(Constants.BITBUCKET_CLOUD_PASSWORD, password);
    return this;
  }

  /**
   * Despite the inherited name, the token does not have to be personal: Bitbucket Cloud accepts a repository, project
   * or workspace access token, or an Atlassian API token. It is sent as a Bearer token and replaces any other authentication settings.
   */
  @NotNull
  @Override
  public BitbucketCloudCommitStatusPublisherFeatureBuilder withPersonalToken(@NotNull String token) {
    clearAuthParameters();
    putParameter(authTypeParameterName(), Constants.AUTH_TYPE_ACCESS_TOKEN);
    putParameter(Constants.BITBUCKET_CLOUD_ACCESS_TOKEN, token);
    return this;
  }

  @Override
  protected void clearAuthParameters() {
    super.clearAuthParameters();
    clearParameter(Constants.BITBUCKET_CLOUD_USERNAME);
    clearParameter(Constants.BITBUCKET_CLOUD_PASSWORD);
    clearParameter(Constants.BITBUCKET_CLOUD_ACCESS_TOKEN);
  }
}
