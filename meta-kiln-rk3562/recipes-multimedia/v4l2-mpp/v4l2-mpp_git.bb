SUMMARY = "V4L2 camera streaming with Rockchip MPP: hardware H.264 and JPEG, WebRTC"
DESCRIPTION = "capture-v4l2-raw-mpp encodes a camera's raw pictures on the SoC's \
video encoder (Rockchip MPP): H.264, and JPEG for snapshots and MJPEG. stream-webrtc \
sends the H.264 to browsers over WebRTC (libdatachannel), stream-http.py serves \
the snapshot, MJPEG and the WebRTC signaling, the same exchange as camera-streamer's \
(Moonraker's webcam service webrtc-camerastreamer). MPP and libdatachannel are built \
statically into the programs, as the project's own build does."
HOMEPAGE = "https://github.com/paxx12/v4l2-mpp"
LICENSE = "GPL-3.0-or-later & Apache-2.0 & MIT & MPL-2.0 & BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=ac7b6379baa6bb16554d9e3fb8797aad \
                    file://deps/mpp/LICENSES/Apache-2.0;md5=7f43e699e0a26fae98c2938092f008d2 \
                    file://deps/mpp/LICENSES/MIT;md5=e8f57dd048e186199433be2c41bd3d6d \
                    file://deps/libdatachannel/LICENSE;md5=815ca599c9df247a0c7f619bab123dad \
                    file://deps/libdatachannel/deps/usrsctp/LICENSE.md;md5=ffcf846341f3856d79a483eafa18e2a5 \
                    file://deps/libdatachannel/deps/libsrtp/LICENSE;md5=2909fcf6f09ffff8430463d91c08c4e1 \
                    file://deps/libdatachannel/deps/libjuice/LICENSE;md5=815ca599c9df247a0c7f619bab123dad \
                    file://deps/libdatachannel/deps/plog/LICENSE;md5=5e2a1e7f8253c4d42c1d8cd06eafdeed \
                    file://deps/libdatachannel/deps/json/LICENSE.MIT;md5=3b489645de9825cca5beeb9a7e18b6eb"

PV = "0+git"
SRCREV_FORMAT = "v4l2mpp_mpp_ldc"
SRCREV_v4l2mpp = "a6ee1476280310a8a2da8701811a0d60e7042613"
SRCREV_mpp = "437bfbeb9567cca9cd9080e3f6954aa9d6a94f18"
# v0.24.9
SRCREV_ldc = "bdd115e4f8f303591cb8d1932efed4375036a112"
SRC_URI = "git://github.com/paxx12/v4l2-mpp.git;protocol=https;branch=main;name=v4l2mpp;destsuffix=${BP} \
           git://github.com/HermanChen/mpp.git;protocol=https;nobranch=1;name=mpp;destsuffix=${BP}/deps/mpp \
           gitsm://github.com/paullouisageneau/libdatachannel.git;protocol=https;nobranch=1;name=ldc;destsuffix=${BP}/deps/libdatachannel \
           file://0001-stream-http-ustreamer-s-paths-as-well.patch \
           file://0002-stream-http-503-without-a-picture.patch \
           file://0003-no-default-STUN-server-no-player-and-control-pages.patch"

S = "${UNPACKDIR}/${BP}"
DEPENDS = "openssl"
RDEPENDS:${PN} = "python3-core python3-json python3-netserver"

inherit cmake pkgconfig

do_configure() {
	:
}

do_compile() {
	tc="-DCMAKE_TOOLCHAIN_FILE=${WORKDIR}/toolchain.cmake -DCMAKE_BUILD_TYPE=Release"
	# MPP, static, where the apps' Makefiles look (deps/mpp/usr-local)
	cmake -S ${S}/deps/mpp -B ${B}/mpp $tc -DBUILD_SHARED_LIBS=OFF -DBUILD_TEST=OFF \
		-DCMAKE_INSTALL_PREFIX=${S}/deps/mpp/usr-local -DCMAKE_INSTALL_LIBDIR=lib
	cmake --build ${B}/mpp ${PARALLEL_MAKE}
	cmake --install ${B}/mpp
	rm -f ${S}/deps/mpp/usr-local/lib/librockchip*.so*
	# libdatachannel, static, in its own build/ (the Makefile's paths)
	cmake -S ${S}/deps/libdatachannel -B ${S}/deps/libdatachannel/build $tc \
		-DNO_EXAMPLES=ON -DNO_TESTS=ON -DNO_WEBSOCKET=ON
	cmake --build ${S}/deps/libdatachannel/build ${PARALLEL_MAKE} --target datachannel-static
	# the apps. Their Makefiles set the flags with ?= and add the libraries'
	# with +=: the base flags go in from the environment (on make's command
	# line they would replace the +=). The .pc file has absolute paths in ${S},
	# not under the sysroot
	export PKG_CONFIG_SYSROOT_DIR=
	CFLAGS="${CFLAGS} -Wall -O2 -MMD -I../../common -I../../common/capture-common" \
		oe_runmake -C ${S}/apps/capture-v4l2-raw-mpp
	CXXFLAGS="${CXXFLAGS} -Wall -O2 -MMD -std=c++17 -I../../common -I../../common/stream-common" \
	LDFLAGS="${LDFLAGS} -static-libstdc++" \
		oe_runmake -C ${S}/apps/stream-webrtc
}

do_install() {
	install -D -m 0755 ${S}/apps/capture-v4l2-raw-mpp/capture-v4l2-raw-mpp ${D}${bindir}/capture-v4l2-raw-mpp
	install -D -m 0755 ${S}/apps/stream-webrtc/stream-webrtc ${D}${bindir}/stream-webrtc
	install -D -m 0755 ${S}/apps/stream-http/stream-http.py ${D}${bindir}/stream-http.py
	install -d ${D}${datadir}/stream-http/html
	install -m 0644 ${S}/apps/stream-http/html/index.html ${S}/apps/stream-http/html/webrtc.html \
		${D}${datadir}/stream-http/html/
}

FILES:${PN} += "${datadir}/stream-http"
