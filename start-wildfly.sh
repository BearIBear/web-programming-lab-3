#!/bin/sh
set -eu

portbase=${1:-}
case "$portbase" in
    ''|0*|*[!0-9]*)
        printf 'Использование: %s PORTBASE\n' "$0" >&2
        exit 1
        ;;
esac
if [ "${#portbase}" -gt 5 ] || [ "$portbase" -lt 1024 ] || [ "$portbase" -gt 65531 ]; then
    printf 'PORTBASE должен быть от 1024 до 65531\n' >&2
    exit 1
fi

: "${JBOSS_HOME:?Укажите путь к WildFly в JBOSS_HOME}"
project_dir=$(CDPATH= cd "$(dirname "$0")" && pwd)
war="$project_dir/target/lab3.war"
if [ ! -f "$war" ]; then
    war="$project_dir/lab3.war"
fi
if [ ! -f "$war" ]; then
    printf 'Соберите target/lab3.war командой mvn package или положите lab3.war в корень проекта\n' >&2
    exit 1
fi

server_dir="$project_dir/.wildfly"
config_dir="$server_dir/configuration"
deployments="$server_dir/deployments"
mkdir -p "$config_dir" "$deployments"

# конфигурацию и WAR держим в каталоге проекта
if [ ! -f "$config_dir/standalone.xml" ]; then
    wildfly_config="$JBOSS_HOME/standalone/configuration"
    cp "$wildfly_config/"*.properties "$config_dir/"
    sed \
        -e 's/name="https" port=/name="https" interface="management" port=/' \
        -e 's/name="txn-recovery-environment" port="4712"/name="txn-recovery-environment" interface="management" port="${lab3.txn.recovery.port}"/' \
        -e 's/name="txn-status-manager" port="4713"/name="txn-status-manager" interface="management" port="${lab3.txn.status.port}"/' \
        "$wildfly_config/standalone.xml" > "$config_dir/standalone.xml.tmp"
    mv "$config_dir/standalone.xml.tmp" "$config_dir/standalone.xml"
fi

cp "$war" "$deployments/lab3.war.tmp"
mv "$deployments/lab3.war.tmp" "$deployments/lab3.war"
touch "$deployments/lab3.war.dodeploy"

exec "$JBOSS_HOME/bin/standalone.sh" -b 0.0.0.0 -bmanagement=127.0.0.1 \
    -Djboss.server.base.dir="$server_dir" \
    -Djboss.socket.binding.port-offset=0 \
    -Djboss.http.port="$portbase" \
    -Djboss.https.port="${WILDFLY_HTTPS_PORT:-$((portbase + 1))}" \
    -Djboss.management.http.port="${WILDFLY_MANAGEMENT_PORT:-$((portbase + 2))}" \
    -Dlab3.txn.recovery.port="${WILDFLY_TX_RECOVERY_PORT:-$((portbase + 3))}" \
    -Dlab3.txn.status.port="${WILDFLY_TX_STATUS_PORT:-$((portbase + 4))}"
