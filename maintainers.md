# KRA OSCU & VSCU API maintainer guide

## Publish to Maven Central

The following section is for maintainers publishing a new release. Consumers do not need JReleaser, a Central Portal token, or PGP keys.

The project uses the JReleaser Gradle plugin to send its staged Maven publication to the Central Publisher Portal. Before a release, create a Central Portal user token and a PGP key pair. Keep the token and private key off GitHub. JReleaser reads secrets from `%USERPROFILE%\.jreleaser\config.toml` on Windows (or `~/.jreleaser/config.toml` on Linux/macOS):

JReleaser requires an enabled release provider even when only deploying to Maven Central. This build configures GitHub as a placeholder provider with a non-credential value and skips both GitHub tagging and releases; no GitHub token is needed for Central publishing.

```toml
JRELEASER_MAVENCENTRAL_USERNAME = "<Central Portal token username>"
JRELEASER_MAVENCENTRAL_PASSWORD = "<Central Portal token password>"
JRELEASER_GPG_PASSPHRASE = "<PGP key passphrase>"
JRELEASER_GPG_PUBLIC_KEY = """-----BEGIN PGP PUBLIC KEY BLOCK-----
<public key contents>
-----END PGP PUBLIC KEY BLOCK-----"""
JRELEASER_GPG_SECRET_KEY = """-----BEGIN PGP PRIVATE KEY BLOCK-----
<private key contents>
-----END PGP PRIVATE KEY BLOCK-----"""
```

Before uploading, publish the public half of the same signing key to a keyserver that Central supports. For example, with GnuPG installed on Windows:

```powershell
gpg --list-keys --fingerprint
gpg --keyserver hkps://keyserver.ubuntu.com --send-keys <your-key-fingerprint>
```

Central also supports `keys.openpgp.org` and `pgp.mit.edu`. Only publish the public key; never send your private key or passphrase to a keyserver.

Release workflow:

1. Run `gradlew.bat jreleaserConfig` to check the release metadata and signing setup.
2. Run `gradlew.bat clean publishMavenJavaPublicationToStagingDeployRepository` to create the Maven repository under `build/staging-deploy`. In IntelliJ, run the Gradle task `publishMavenJavaPublicationToStagingDeployRepository` from the `publishing` task group.
3. In PowerShell, run `$env:JRELEASER_MAVENCENTRAL_STAGE = 'UPLOAD'` and then `gradlew.bat jreleaserDeploy`. This uploads a staged deployment without publishing it yet.
4. Review the staged deployment in the Central Portal. Once it passes validation and you approve publishing, set `$env:JRELEASER_MAVENCENTRAL_STAGE = 'PUBLISH'` and `$env:JRELEASER_MAVENCENTRAL_SONATYPE_DEPLOYMENT_ID = '<deployment-id>'`, then run `gradlew.bat jreleaserDeploy` again. JReleaser writes the deployment ID to `out/jreleaser/output.properties`.

If Central marks an uploaded deployment as failed, fix the reported problem and upload a new deployment; do not try to publish the failed deployment ID.

Choose a new `version` in `build.gradle` for each release. Central versions cannot be overwritten after publication. Sonatype does not provide an official Gradle Portal plugin; this project uses JReleaser, which Sonatype lists as a community option. [JReleaser Central Portal example](https://jreleaser.org/guide/latest/examples/maven/maven-central.html) · [Sonatype Gradle publishing guidance](https://central.sonatype.org/publish/publish-portal-gradle/)
