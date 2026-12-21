// This is a huge build matrix! so it's better to find problems rather than failing prematurely.
val PrimaryJava = JavaSpec.temurin("17")
val LTSJava = JavaSpec.temurin("25")
ThisBuild / githubWorkflowJavaVersions := Seq(
  PrimaryJava,
  JavaSpec.temurin("21"),
  LTSJava
)
ThisBuild / githubWorkflowBuildMatrixFailFast := Some(false)
ThisBuild / tlSiteJavaVersion := LTSJava
ThisBuild / githubWorkflowOSes := Seq(
  "ubuntu-24.04",
  // "windows-2025", // windows is still a pain to build for, if anyone wants it, give a PR
  "macos-latest"
)

ThisBuild / githubWorkflowBuildMatrixExclusions ++= githubWorkflowOSes.value
  .filter(_ != "ubuntu-latest")
  .flatMap(os =>
    Seq(
      MatrixExclude(Map("project" -> "rootJS", "os" -> os)),
      MatrixExclude(Map("project" -> "rootJVM", "os" -> os))
    )
  )

ThisBuild / githubWorkflowJobSetup ++= Seq(
  WorkflowStep.Run(
    List("sudo apt-get update", "sudo apt-get install libyaml-dev"),
    name = Some("Install libyaml (ubuntu)"),
    cond =
      Some("startsWith(matrix.os, 'ubuntu') && matrix.project == 'rootNative'")
  ),
  WorkflowStep.Run(
    List("brew install libyaml"),
    name = Some("Install libyaml (macos)"),
    cond =
      Some("startsWith(matrix.os, 'macos') && matrix.project == 'rootNative'")
  ),
  WorkflowStep.Run(
    List(
      "vcpkg integrate install",
      "vcpkg install --triplet x64-windows libyaml"
    ),
    name = Some("Install libyaml (windows)"),
    cond =
      Some("startsWith(matrix.os, 'windows') && matrix.project == 'rootNative'")
  )
)

ThisBuild / githubWorkflowAddedJobs += WorkflowJob(
  id = "post-build",
  name = "post build",
  needs = List("build"),
  steps = List(
    WorkflowStep.Run(
      commands = List("echo success!"),
      name = Some("post build")
    )
  ),
  scalas = Nil,
  javas = Nil
)
