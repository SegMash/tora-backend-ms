FROM master:5000/ncso/centos7jre8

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
