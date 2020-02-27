#!/bin/sh
#
# ===================================================================================
# Java startup script
#
# Usage:
#    ./startup.sh <jar> [args]
#
# Where:
#   jar  - Path to Spring Boot JAR file
#   args - Optional arguments for Spring Boot applicatio
#
# Supported environment vairables:
#
# JAVA_GC_LOGS_ENABLED     Turn on/off GC logging. By default, GC logging is disabled.
#                          Once the GC logging turned off, other JAVA_GC_* variables can be ignored.
# JAVA_GC_LOGS_DIR         Directory to which GC logs should be written. By default, /var/log/java
# JAVA_GC_LOGS_NUMBER      Number of GC log files to creation during rotation. Default value - 5.
# JAVA_GC_LOGS_SIZE        GC log file size before it gets rotated (in megabytes). Default value - 10
# JAVA_HEAP_DUMPS_ENABLED  Enables/disables generation of JVM heap dumps upon of out-of-memory error.
#                          Once disabled, other JAVA_HEAP_* variables can be ignored.
# JAVA_HEAP_DUMP_DIR       Directory in which heap dumps should be generated. By default, /var/log/java
# JAVA_DEBUG_ENABLED       Enables/disables JVM debug options. By default, debugger is turned off.
#                          Once disabled, other JAVA_DEBUG_* variables can be ignored.
# JAVA_DEBUG_SUSPEND       Enables (y) or disables (n) JVM suspension at startup. By default, JVM will resume.
# JAVA_DEBUG_PORT          JVM port for remote debugging. By default, 5005
# JAVA_HEAP_SIZE           JVM heap size in megabytes. The same value is used for both min/max boundaries.
#                          Default value is 512.
# PNAME                    Custom process name of JVM instance. If not specified, 'jvm' will be used.
# TRUSTSTORE_PATH          Path to trust store file
# TRUSTSTORE_PASSWORD      Trust store password
# TRUSTSTORE_TYPE          Trust store type (PKCS12/JKS)
# KEYSTORE_PATH            Path to key store file
# KEYSTORE_PASSWORD        Key store password
# KEYSTORE_TYPE            Key store type (PKCS12/JKS)

if [ "$#" -eq 0 ]; then
  echo "Usage: $0 <jar> [args]"
  exit 1
fi

JAVA_OPTS=""

if [ "${JAVA_GC_LOGS_ENABLED}" = "true" ]; then
  JAVA_OPTS="${JAVA_OPTS} -Xloggc:${JAVA_GC_LOGS_DIR-/var/log/java}/${PNAME-jvm}-gc.log"
  JAVA_OPTS="${JAVA_OPTS} -XX:+PrintGCTimeStamps"
  JAVA_OPTS="${JAVA_OPTS} -XX:+PrintGCDetails"
  JAVA_OPTS="${JAVA_OPTS} -XX:+UseGCLogFileRotation"
  JAVA_OPTS="${JAVA_OPTS} -XX:NumberOfGCLogFiles=${JAVA_GC_LOGS_NUMBER-5}"
  JAVA_OPTS="${JAVA_OPTS} -XX:GCLogFileSize=${JAVA_GC_LOGS_SIZE-10}M"
fi

if [ "${JAVA_HEAP_DUMPS_ENABLED}" = "true" ]; then
  JAVA_OPTS="${JAVA_OPTS} -XX:HeapDumpPath=${JAVA_HEAP_DUMP_DIR-/var/log/java}/${PNAME-jvm}-heapdump.hprof"
  JAVA_OPTS="${JAVA_OPTS} -XX:+HeapDumpOnOutOfMemoryError"
  JAVA_OPTS="${JAVA_OPTS} -XX:ErrorFile=${JAVA_HEAP_DUMP_DIR-/var/log/java}/${PNAME-jvm}-hs_err_pid.log"
fi

JAVA_OPTS="${JAVA_OPTS} -agentlib:jdwp=transport=dt_socket,server=y,suspend=${JAVA_DEBUG_SUSPEND-n},address=${JAVA_DEBUG_PORT-5005}"

#JAVA_OPTS="${JAVA_OPTS} -Xmx${JAVA_HEAP_SIZE-512}m"
#JAVA_OPTS="${JAVA_OPTS} -Xms${JAVA_HEAP_SIZE-512}m"
JAVA_OPTS="${JAVA_OPTS} -Xss2m -Xms2g -Xmx6g"
JAVA_OPTS="${JAVA_OPTS} -XX:+UseGCOverheadLimit"
JAVA_OPTS="${JAVA_OPTS} -XX:ParallelGCThreads=2"

if [ "${TRUSTSTORE_PATH}" != "" ]; then
  JAVA_OPTS="${JAVA_OPTS} -Djavax.net.ssl.trustStore=${TRUSTSTORE_PATH}"
  JAVA_OPTS="${JAVA_OPTS} -Djavax.net.ssl.trustStorePassword=${TRUSTSTORE_PASSWORD}"
  JAVA_OPTS="${JAVA_OPTS} -Djavax.net.ssl.trustStoreType=${TRUSTSTORE_TYPE}"
fi

if [ "${KEYSTORE_PATH}" != "" ]; then
  JAVA_OPTS="${JAVA_OPTS} -Djavax.net.ssl.keyStore=${KEYSTORE_PATH}"
  JAVA_OPTS="${JAVA_OPTS} -Djavax.net.ssl.keyStorePassword=${KEYSTORE_PASSWORD}"
  JAVA_OPTS="${JAVA_OPTS} -Djavax.net.ssl.keyStoreType=${KEYSTORE_TYPE}"
fi

REPLICA_ID=`echo ${PNAME} | awk -F- '{print $NF}'`

JAVA_OPTS="${JAVA_OPTS} -Dfile.encoding=UTF8 -Djava.library.path=/usr/lib64/atlas -Denv.app.instanceId=$REPLICA_ID"

/usr/bin/java ${JAVA_OPTS} -jar $@
