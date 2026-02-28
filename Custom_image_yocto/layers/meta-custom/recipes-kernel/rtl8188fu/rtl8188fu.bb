SUMMARY = "Driver RTL8188FU pour Yocto"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://LICENSE;md5=b234ee4d69f5fce4486a80fdaf4a4263"

SRC_URI = " \
    git://github.com/ulli-kroll/rtl8188fu.git;branch=master;protocol=https \
    file://rtl8188fu.conf \
"
SRCREV = "a44545799d17d7d7d3c0fdb1f08f7b9a5a55a3e2"

S = "${WORKDIR}/git"

DEPENDS = "virtual/kernel"
inherit module

MODULE_NAME = "8188fu"

EXTRA_OEMAKE = " \
    KSRC=${STAGING_KERNEL_DIR} \
    ARCH=${ARCH} \
    CROSS_COMPILE=${TARGET_PREFIX} \
"

do_install() {
    install -d ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/net/wireless
    install -m 0644 ${S}/${MODULE_NAME}.ko ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/kernel/drivers/net/wireless

    # Chargement automatique au démarrage
    install -d ${D}${sysconfdir}/modules-load.d
    echo "${MODULE_NAME}" > ${D}${sysconfdir}/modules-load.d/rtl8188fu.conf
}

# Inclure le firmware
FILES:${PN} += " \
    ${nonarch_base_libdir}/firmware/rtlwifi/rtl8188fufw.bin \
"

do_install:append() {
    install -d ${D}${nonarch_base_libdir}/firmware/rtlwifi
    install -m 0644 ${S}/rtl8188fufw.bin ${D}${nonarch_base_libdir}/firmware/rtlwifi/
}
