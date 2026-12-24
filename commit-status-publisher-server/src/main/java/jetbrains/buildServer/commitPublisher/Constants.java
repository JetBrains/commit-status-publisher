

/*
 * Copyright 2000-2024 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package jetbrains.buildServer.commitPublisher;

import jetbrains.buildServer.ssh.ServerSshKeyManager;
import jetbrains.buildServer.users.PropertyKey;
import jetbrains.buildServer.users.SimplePropertyKey;
import org.jetbrains.annotations.NotNull;

public class Constants {

  public final static String COMMIT_STATUS_PUBLISHER_PROBLEM_TYPE = "COMMIT_STATUS_PUBLISHER_PROBLEM";

  public static final String VCS_ROOT_ID_PARAM = "vcsRootId";
  public static final String PUBLISHER_ID_PARAM = "publisherId";
  public static final String USER_AUTO_FAVORITE_IMPORTANT_BUILDS_PROPERTY = "automaticallyMarkImportantBuildsAsFavorite";
  public static final String BUILD_PULL_REQUEST_AUTHOR_PARAMETER = "teamcity.pullRequest.author";
  // shared with the "Builds related to me" option of the favorite builds page, which the same property shows or hides
  public static final String AUTO_FAVORITE_IMPORTANT_BUILDS_ENABLED = "teamcity.properties.automaticallyMarkImportantBuildsAsFavorite.enabled";
  public static final String PULL_REQUEST_TAG_LABEL = "pull-request";
  public static final PropertyKey USER_AUTO_FAVORITE_PROPERTY = new SimplePropertyKey(Constants.USER_AUTO_FAVORITE_IMPORTANT_BUILDS_PROPERTY);


  public static final String PASSWORD = "password";
  public static final String TEST_CONNECTION_PARAM = "testconnection";
  public static final String TEST_CONNECTION_YES = "yes";
  public static final String GIT_VCS_NAME = "jetbrains.git";
  public static final String GIT_URL_PARAMETER = "url";

  public static final String AUTH_TYPE = "authType";
  public static final String AUTH_TYPE_ACCESS_TOKEN = "token";
  public static final String AUTH_TYPE_STORED_TOKEN = "storedToken";

  public static final String AUTH_TYPE_VCS = "vcsRoot";
  public static final String TOKEN_ID = "tokenId";
  public static final String VCS_AUTH_METHOD = "authMethod";
  public static final String VCS_AUTH_METHOD_ANONYMOUS = "ANONYMOUS";

  public static final String UPSOURCE_PUBLISHER_ID = "upsourcePublisher";
  public static final String UPSOURCE_SERVER_URL = "upsourceServerUrl";
  public static final String UPSOURCE_PROJECT_ID = "upsourceProjectId";
  public static final String UPSOURCE_USERNAME = "upsourceUsername";
  public static final String UPSOURCE_PASSWORD = "secure:upsourcePassword";

  public static final String STASH_PUBLISHER_ID = "atlassianStashPublisher";
  public static final String STASH_BASE_URL = "stashBaseUrl";
  public static final String STASH_USERNAME = "stashUsername";
  public static final String STASH_PASSWORD = "secure:stashPassword";
  public static final String STASH_OAUTH_PROVIDER_TYPE = "BitbucketServer";

  public static final String GERRIT_PUBLISHER_ID = "gerritStatusPublisher";
  public static final String GERRIT_SERVER = "gerritServer";
  public static final String GERRIT_PROJECT = "gerritProject";
  public static final String GERRIT_USERNAME = "gerritUsername";
  public static final String GERRIT_SUCCESS_VOTE = "successVote";
  public static final String GERRIT_FAILURE_VOTE = "failureVote";
  public static final String GERRIT_LABEL = "label";

  public static final String GITHUB_PUBLISHER_ID = "githubStatusPublisher";
  public static final String GITHUB_SERVER = "github_host";
  public static final String GITHUB_AUTH_TYPE = "github_authentication_type";
  public static final String GITHUB_USERNAME = "github_username";
  public static final String GITHUB_PASSWORD = "secure:github_password";
  public static final String GITHUB_PASSWORD_DEPRECATED = "github_password";
  public static final String GITHUB_TOKEN = "secure:github_access_token";
  public static final String GITHUB_OAUTH_USER = "github_oauth_user";
  public static final String GITHUB_OAUTH_PROVIDER_ID = "github_oauth_provider_id";
  public static final String BUILD_CUSTOM_NAME = "build_custom_name";

  public static final String BITBUCKET_PUBLISHER_ID = "bitbucketCloudPublisher";
  public static final String BITBUCKET_CLOUD_USERNAME = "bitbucketUsername";
  public static final String BITBUCKET_CLOUD_PASSWORD = "secure:bitbucketPassword";
  public static final String BITBUCKET_CLOUD_ACCESS_TOKEN = "secure:bitbucketCloudAccessToken";

  public static final String GITLAB_PUBLISHER_ID = "gitlabStatusPublisher";
  public static final String GITLAB_API_URL = "gitlabApiUrl";
  public static final String GITLAB_TOKEN = "secure:gitlabAccessToken";
  public static final String STATUSES_TO_LOAD_THRESHOLD_PROPERTY = "teamcity.commitStatusPubliser.statusesToLoad.threshold";
  public static final int STATUSES_TO_LOAD_THRESHOLD_DEFAULT_VAL = 50;
  public static final String GITLAB_FEATURE_TOGGLE_MERGE_RESULTS = "commitStatusPubliser.gitlab.supportMergeResults";

  public static final String BUILD_NAME_CUSTOMIZATION_TOGGLE_ENABLE = "teamcity.commitStatusPublisher.buildName.customization.enable";

  public static final String GITHUB_CUSTOM_CONTEXT_BUILD_PARAM_OUTDATED = "teamcity.commitStatusPublisher.githubContext";

  /**
   * If enabled, intermidiate failure status won't be published if test retries support is enabled
   * @since 2025.07.01
   */
  public static final String CHECK_TEST_RETRIES_SUPPORT_TOGGLE = "teamcity.commitStatusPublisher.checkTestRetriesSupport";

  @NotNull
  public String getVcsRootIdParam() {
    return VCS_ROOT_ID_PARAM;
  }

  @NotNull
  public String getPublisherIdParam() {
    return PUBLISHER_ID_PARAM;
  }

  @NotNull
  public String getAuthType() {
    return AUTH_TYPE;
  }

  @NotNull
  public String getAuthTypePassword() {
    return PASSWORD;
  }

  @NotNull
  public String getAuthTypeAccessToken() {
    return AUTH_TYPE_ACCESS_TOKEN;
  }

  @NotNull
  public String getAuthTypeStoredToken() {
    return AUTH_TYPE_STORED_TOKEN;
  }

  @NotNull
  public String getAuthTypeVCS() {
    return AUTH_TYPE_VCS;
  }

  @NotNull
  public String getTokenId() {
    return TOKEN_ID;
  }

  @NotNull
  public String getUpsourceServerUrl() {
    return UPSOURCE_SERVER_URL;
  }

  @NotNull
  public String getUpsourceProjectId() {
    return UPSOURCE_PROJECT_ID;
  }

  @NotNull
  public String getUpsourceUsername() {
    return UPSOURCE_USERNAME;
  }

  @NotNull
  public String getUpsourcePassword() {
    return UPSOURCE_PASSWORD;
  }

  @NotNull
  public String getSshKey() {
    return ServerSshKeyManager.TEAMCITY_SSH_KEY_PROP;
  }

  @NotNull
  public String getStashBaseUrl() {
    return STASH_BASE_URL;
  }

  @NotNull
  public String getStashUsername() {
    return STASH_USERNAME;
  }

  @NotNull
  public String getStashPassword() {
    return STASH_PASSWORD;
  }

  @NotNull
  public String getStashOauthProviderType() {
    return STASH_OAUTH_PROVIDER_TYPE;
  }

  @NotNull
  public String getGerritServer() {
    return GERRIT_SERVER;
  }

  @NotNull
  public String getGerritProject() {
    return GERRIT_PROJECT;
  }

  @NotNull
  public String getGerritLabel() {
    return GERRIT_LABEL;
  }

  @NotNull
  public String getGerritUsername() {
    return GERRIT_USERNAME;
  }

  @NotNull
  public String getGerritSuccessVote() {
    return GERRIT_SUCCESS_VOTE;
  }

  @NotNull
  public String getGerritFailureVote() {
    return GERRIT_FAILURE_VOTE;
  }

  @NotNull
  public String getBitbucketCloudUsername() {
    return BITBUCKET_CLOUD_USERNAME;
  }

  @NotNull
  public String getBitbucketCloudPassword() {
    return BITBUCKET_CLOUD_PASSWORD;
  }

  @NotNull
  public String getBitbucketCloudAccessToken() {
    return BITBUCKET_CLOUD_ACCESS_TOKEN;
  }

  @NotNull
  public String getGitlabPublisherId() {
    return GITLAB_PUBLISHER_ID;
  }

  @NotNull
  public String getGitlabServer() {
    return GITLAB_API_URL;
  }

  @NotNull
  public String getGitlabToken() {
    return GITLAB_TOKEN;
  }

  @NotNull
  public String getBuildName() {
    return BUILD_CUSTOM_NAME;
  }
}