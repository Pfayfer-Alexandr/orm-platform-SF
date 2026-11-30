#!/usr/bin/env sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# Maven Wrapper
set -e

MAVEN_WRAPPER_VERSION=3.1.0
MAVEN_WRAPPER_ORG=io.takari.maven
MAVEN_WRAPPER_ARTIFACT=maven-wrapper
MAVEN_WRAPPER_PACKAGE=maven-wrapper
MAVEN_WRAPPER_URL=https://repo.maven.apache.org/maven2/io/takari/maven/maven-wrapper/3.1.0/maven-wrapper-3.1.0.jar

# Locate the Maven Wrapper JAR
WRAPPER_JAR=".mvn/wrapper/maven-wrapper.jar"
if [ ! -f "$WRAPPER_JAR" ]; then
    echo "Downloading Maven Wrapper..."
    mkdir -p .mvn/wrapper
    if command -v curl >/dev/null 2>&1; then
        curl -fL -o "$WRAPPER_JAR" "$MAVEN_WRAPPER_URL"
    elif command -v wget >/dev/null 2>&1; then
        wget -q -O "$WRAPPER_JAR" "$MAVEN_WRAPPER_URL"
    else
        echo "Error: curl or wget is required to download Maven Wrapper" >&2
        exit 1
    fi
fi

# Run Maven
exec java $MAVEN_OPTS -jar "$WRAPPER_JAR" "$@"