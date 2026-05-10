@REM Maven Wrapper for Windows
@setlocal
@set MAVEN_DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip
@set MAVEN_PROJECTBASEDIR=%CD%
@if not exist "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar" (
  echo Maven wrapper jar not found. Please download it manually.
  exit /b 1
)
@set JAVA_HOME=%JAVA_HOME%
@if "%JAVA_HOME%"=="" (
  @for %%i in (java.exe) do @set JAVA_EXE=%%~$PATH:i
) else (
  @set JAVA_EXE=%JAVA_HOME%\bin\java.exe
)
@"%JAVA_EXE%" -classpath "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain %*
