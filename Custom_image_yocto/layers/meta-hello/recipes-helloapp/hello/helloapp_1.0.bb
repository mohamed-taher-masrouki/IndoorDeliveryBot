DESCRIPTION = "Hello-my first recipe"
SECTION = "Mywork"
LICENSE="CLOSED"
SRC_URI = "file://helloapp.c"
S = "${WORKDIR}"
do_compile(){
    
    ${CC} ${WORKDIR}/helloapp.c ${LDFLAGS} -o ${WORKDIR}/helloapp
}
do_install(){
    # Your code here
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/helloapp.c ${D}${bindir}
}
