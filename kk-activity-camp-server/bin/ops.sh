#NacosInstanceIp=`ifconfig eth0 | grep -E -o '[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}' | head -1`
deregister_nacos() {
	echo "###################################################################"
	echo "start deregister nacos instance."
	NACOS_URI='/nacos/v1/ns/instance'
	echo "nacos NACOS_ADDR:    ${NACOS_ADDR}"
	echo "nacos NACOS_PORT:    ${NACOS_PORT}"
	echo "nacos NACOS_URI:     ${NACOS_URI}"
	echo "nacos serviceName:   ${NacosServiceName}"
	echo "nacos instance ip:   ${NacosInstanceIp}"
	echo "nacos instance port: ${NacosInstancePort}"
	echo "nacos namespaceId:   ${NacosNameSpacceId}"
	if [[  "${NACOS_ADDR}x" != "x"  &&  "${NACOS_PORT}x" != "x"  &&  "${NACOS_URI}x" != "x"  ]]
	then
		NacosDeregisterUrl="http://${NACOS_ADDR}:${NACOS_PORT}${NACOS_URI}"
	else
		echo "ERROR: NacosDeregisterUrl parameter error."
	fi
	if [[ ! -z "${NacosDeregisterUrl}"  &&  ! -z ${NacosServiceName} && ! -z ${NacosInstanceIp} && ! -z ${NacosInstancePort} &&  ! -z ${NacosNameSpacceId} ]]
	then
		echo curl -X DELETE "${NacosDeregisterUrl}?serviceName=${NacosServiceName}&ip=${NacosInstanceIp}&port=${NacosInstancePort}&namespaceId=${NacosNameSpacceId}"
		curl -X DELETE "${NacosDeregisterUrl}?serviceName=${NacosServiceName}&ip=${NacosInstanceIp}&port=${NacosInstancePort}&namespaceId=${NacosNameSpacceId}"
		echo "\n"
	else
		echo "ERROR: parameter error, deregister nacos failed."
	fi
        echo "end deregister nacos instance."
	echo "###################################################################"
}
offline_nacos() {
        echo "###################################################################"
        echo "start offline nacos instance."
        NACOS_URI='/nacos/v1/ns/instance'
        echo "nacos NACOS_ADDR:    ${NACOS_ADDR}"
        echo "nacos NACOS_PORT:    ${NACOS_PORT}"
        echo "nacos NACOS_URI:     ${NACOS_URI}"
        echo "nacos serviceName:   ${NacosServiceName}"
        echo "nacos instance ip:   ${NacosInstanceIp}"
        echo "nacos instance port: ${NacosInstancePort}"
        echo "nacos namespaceId:   ${NacosNameSpacceId}"
        if [[  "${NACOS_ADDR}x" != "x"  &&  "${NACOS_PORT}x" != "x"  &&  "${NACOS_URI}x" != "x"  ]]
        then
                NacosDeregisterUrl="http://${NACOS_ADDR}:${NACOS_PORT}${NACOS_URI}"
        else
                echo "ERROR: NacosDeregisterUrl parameter errora offline nacos failed."
        fi
        if [[ ! -z "${NacosDeregisterUrl}"  &&  ! -z ${NacosServiceName} && ! -z ${NacosInstanceIp} && ! -z ${NacosInstancePort} &&  ! -z ${NacosNameSpacceId} ]]
        then
                echo curl -X PUT "${NacosDeregisterUrl}?serviceName=${NacosServiceName}&ip=${NacosInstanceIp}&port=${NacosInstancePort}&namespaceId=${NacosNameSpacceId}&enabled=false"
                curl -X PUT "${NacosDeregisterUrl}?serviceName=${NacosServiceName}&ip=${NacosInstanceIp}&port=${NacosInstancePort}&namespaceId=${NacosNameSpacceId}&enabled=false"
                echo -e "\n"
        else
                echo "ERROR: parameter error, offline nacos failed."
        fi
        echo "end deregister nacos instance."
        echo "###################################################################"
}
java_oom_ops() {
	echo "###################################################################"
	echo "start java oom operation."
	curr_dir=$(dirname $(readlink -f "$0"))
	process_home=`dirname ${curr_dir}`
	echo "process_home: ${process_home}"
	java_pid=`ps aux | grep java | grep ${process_home} | grep -v 'grep' | awk '{print $2}'`
	echo "java_pid: ${java_pid}"
	java_process_count=`echo "$java_pid" | wc -l`
    if [[ ! -z "${java_pid}" && "${java_process_count}x" == 1x ]]
	then
		echo "kill java process, pid: ${java_pid}"
		kill -9 ${java_pid}
	else
		echo "not found java process. process_home: ${process_home}"
	fi
	offline_nacos
	echo "end java oom operation."
	echo "###################################################################"
}
env_properties=$(dirname $(readlink -f "$0"))/env.properties
echo  "env_properties: ${env_properties}"
if [ -f ${env_properties} ]
then
	. ${env_properties}
fi
#echo ${env_properties}
case $1 in
"nacos_deregister")
	deregister_nacos
	;;
"nacos_offline")
	offline_nacos
;;
"java_oom")
	java_oom_ops
;;
*)
	echo "unknow parameter, \$1 is $1"
;;
esac