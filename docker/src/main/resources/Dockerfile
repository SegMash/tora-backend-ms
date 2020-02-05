FROM ncso/centos7jre8
RUN yum install epel-release -y
RUN yum install openblas openblas-devel -y
RUN yum install blas blas-devel -y
RUN yum install atlas-devel -y
RUN yum install lapack-devel -y
RUN yum-config-manager --add-repo https://yum.repos.intel.com/setup/intelproducts.repo
RUN yum install intel-mkl -y
ENV LD_PRELOAD=/opt/intel/compilers_and_libraries_2020.0.166/linux/mkl/lib/intel64_lin/libmkl_def.so:/opt/intel/compilers_and_libraries_2020.0.166/linux/mkl/lib/intel64_lin/libmkl_avx2.so:/opt/intel/compilers_and_libraries_2020.0.166/linux/mkl/lib/intel64_lin/libmkl_core.so:/opt/intel/compilers_and_libraries_2020.0.166/linux/mkl/lib/intel64_lin/libmkl_intel_lp64.so:/opt/intel/compilers_and_libraries_2020.0.166/linux/mkl/lib/intel64_lin/libmkl_intel_thread.so:/opt/intel/compilers_and_libraries_2020.0.166/linux/compiler/lib/intel64_lin/libiomp5.so
ENV LD_LIBRARY_PATH=/usr/lib64:/usr/lib64/atlas
ENV LIBRARY_PATH=/usr/lib64:/usr/lib64/atlas
ENV TORA_HOME=/opt/tora \
    WORK_DIR=/home/appuser \
    HOME=/home/appuser
RUN mkdir -p $TORA_HOME/var && \
    mkdir -p $TORA_HOME/apps && \
    mkdir -p $TORA_HOME/bin && \
    mkdir -p $TORA_HOME/etc && \
    ln -s $TORA_HOME/etc /etc/opt/tora && \
    mkdir -p /var/log/tora && \
    ln -s /var/log/tora $TORA_HOME/var/log && \
    groupadd -r appgroup -g 1000 && \
    useradd -u 1000 -r -g appgroup -m -d $HOME -s /sbin/nologin -c "App user" appuser && \
    chmod 755 $TORA_HOME/bin

COPY *.jar $TORA_HOME/apps/
COPY startup.sh $TORA_HOME/bin/
RUN chmod 755 $TORA_HOME/bin/startup.sh
WORKDIR $WORK_DIR

USER appuser
RUN mkdir -p $WORK_DIR/SaveWorkDir
ENTRYPOINT $TORA_HOME/bin/startup.sh \
           $TORA_HOME/apps/tora-backend-ms-startup.jar \
           --spring.config.additional-location=file:$TORA_HOME/etc/
