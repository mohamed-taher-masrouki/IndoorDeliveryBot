SUMMARY = "Python Hello World for Yocto tutorial"
SECTION = "custom"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"
SRC_URI  = "file://detection.py \
	    file://yolov4-tiny.cfg \
            file://yolov4-tiny.weights \
            file://coco.names \
            file://detection.service \
"

SYSTEMD_SERVICE:${PN} = "detection.service"
inherit systemd

RDEPENDS:${PN} += "python3-core"
RDEPENDS:${PN} += "python3-modules"
RDEPENDS:${PN} += "opencv-staticdev"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/detection.py ${D}${bindir}
    install -m 0644 ${WORKDIR}/yolov4-tiny.cfg ${D}${bindir}
    install -m 0644 ${WORKDIR}/yolov4-tiny.weights ${D}${bindir}
    install -m 0644 ${WORKDIR}/coco.names ${D}${bindir}
    
    
    # Installer le fichier systemd
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/detection.service ${D}${systemd_system_unitdir}/

}

FILES:${PN} += "${bindir}/detection.py"

FILES:${PN} += "${systemd_system_unitdir}/detection.service"

