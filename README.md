# 🛠 Building a Custom Yocto Image with ROS 1 Melodic for NVIDIA Jetson Nano

## 1️⃣ Project Overview

This project describes the creation of a **custom embedded Linux image** with **ROS 1 Melodic** using the **Yocto Project** for NVIDIA Jetson Nano.

The goal is to generate a **complete image** including all packages and tools needed for robotics development:

* **ROS 1 packages and dependencies** for running nodes and handling ROS communication.
* **CUDA libraries and frameworks** to leverage NVIDIA GPU acceleration.
* **NVIDIA TensorRT** for AI model optimization and inference.
* **OpenCV with CUDA support** for image processing and computer vision.
* **Additional development and debugging tools** required for robotics applications.

---

## 2️⃣ Yocto Submodules and Their Roles

| Submodule | Role |
|-----------|------|
| `poky` | Provides the core Yocto build system and reference distribution. |
| `meta-openembedded` | Contains additional open-source layers for general-purpose packages. |
| `meta-virtualization` | Provides layers for virtualization support, like containers and QEMU. |
| `meta-mender` | Provides layers to integrate Mender for robust over-the-air updates. |
| `meta-mender-community` | Adds community-maintained Mender layers and additional tools. |
| `meta-tegra` | NVIDIA-specific layers for Jetson boards, drivers, and BSP support. |
| `meta-tegra-community` | Community-contributed NVIDIA Jetson layers and extensions. |

---

## 3️⃣ Steps to Build a Custom Yocto Image with ROS 1 Melodic

### Step 0. Clone meta-tegra BSP and initialize submodules

```bash
git clone https://github.com/OE4T/tegra-demo-distro -b honister tegra-bsp-honister
cd tegra-bsp-honister/
git submodule update --init
```

### Step 1. Add meta ROS 1 Melodic layer

```bash
git clone -b honister-melodic https://github.com/vmayoral/meta-ros repos/meta-ros
ln -s $(pwd)/repos/meta-ros $(pwd)/layers/meta-ros
```

### Step 2. Build base BSP for Jetson Nano

```bash
. setup-env --machine jetson-nano-2gb-devkit --distro tegrademo build
```

### Step 3. Configure meta-layers in Yocto

Edit `build/conf/bblayers.conf`:

```conf
ROS_OE_RELEASE_SERIES = "honister"
ROS_DISTRO = "melodic"

BBLAYERS ?= " \
  ${TOPDIR}/layers/meta \
  ${TOPDIR}/layers/meta-tegra \
  ${TOPDIR}/layers/meta-tegra/contrib \
  ${TOPDIR}/layers/meta-oe \
  ${TOPDIR}/layers/meta-python \
  ${TOPDIR}/layers/meta-networking \
  ${TOPDIR}/layers/meta-filesystems \
  ${TOPDIR}/layers/meta-virtualization \
  ${TOPDIR}/layers/meta-tegra-community \
  ${TOPDIR}/layers/meta-tegra-support \
  ${TOPDIR}/layers/meta-demo-ci \
  ${TOPDIR}/layers/meta-tegrademo \
  ${TOPDIR}/layers/meta-ros/meta-ros-python2 \
  ${TOPDIR}/layers/meta-python2 \
  ${TOPDIR}/layers/meta-selinux \
  ${TOPDIR}/layers/meta-ros/meta-ros-common \
  ${TOPDIR}/layers/meta-ros/meta-ros1 \
  ${TOPDIR}/layers/meta-ros/meta-ros1-melodic \
  ${TOPDIR}/repos/meta-openembedded/meta-multimedia \
"
```

> Notes:  
> * `meta-ros1` and `meta-ros1-melodic` are required to build ROS 1 Melodic.  
> * `meta-ros-python2` is required because ROS 1 uses Python 2.

---

### Step 4. Create Yocto recipe for ROS 1 Melodic image

```bash
mkdir -p layers/meta-tegrademo/recipes-demo/images/
```

Create `demo-image-robotics.bb`:

```bash
cat << 'EOF' > layers/meta-tegrademo/recipes-demo/images/demo-image-robotics.bb
require demo-image-full.bb

SUMMARY = "An image with ROS 1 Melodic base, CUDA, OpenCV, TensorRT, Wi-Fi, and development tools"
DESCRIPTION = "${SUMMARY}"

inherit ros_distro_melodic
inherit ros_image

TOOLCHAIN_HOST_TASK:append = " nativesdk-packagegroup-cuda-sdk-host"

# Dépendances build pour ROS 1 Melodic (Python 2.7)
ROS1_BUILD_DEPENDENCIES = " \
    cmake \
    catkin \
    python-catkin-pkg \
    python-rosdep \
    python-rosinstall \
    python-wstool \
    python-rosdistro \
    python-empy \
    python-nose \
    libtinyxml-dev \
"

# Image install : ROS 1 Melodic SANS outils graphiques
IMAGE_INSTALL:append = " \
    ros-core \
    ros-base \
    ros-comm \
    ros-environment \
    roscpp \
    rospy \
    std-msgs \
    geometry-msgs \
    nav-msgs \
    tf \
    tf2 \
    tf2-ros \
    catkin \
    sensor-msgs \
    roslaunch \
    robot-state-publisher \
    joint-state-publisher \
    move-base \
    amcl \
    map-server \
    gmapping \
    global-planner \
    base-local-planner \
    costmap-2d \
    dwa-local-planner \
    dwb-local-planner \  
    rplidar-ros \ 
    rosbag \
    rostopic \
    rosnode \
    rosservice \
    rosparam \
    ${ROS1_BUILD_DEPENDENCIES} \
    opencv-staticdev \
    lttng-tools lttng-modules lttng-ust \
    libstdc++ \
    libstdc++-dev \
    libnvvpi1 \
    libnvvpi1-dev \
    packagegroup-core-buildessential \
    apt \
    dpkg \
    nano \
    kernel-module-uvcvideo \
    python-pip \
    python3-pip \
    gnupg \
    libselinux \
    libftdi \
    kernel-module-cp210x \
    cuda-nvcc \
    cuda-nvcc-headers \
    python3-tensorrt \
    tensorrt-core \
    tensorrt-plugins \
    tensorrt-plugins-prebuilt \
    cuda-command-line-tools \
    cuda-compiler \
    cuda-cudart \
    cuda-cuobjdump \
    cuda-cupti \
    cuda-driver \
    cuda-gdb \
    cuda-libraries \
    cuda-memcheck \
    cuda-nvdisasm \
    cuda-nvgraph \
    cuda-nvml \
    cuda-nvprof \
    cuda-nvprune \
    cuda-nvrtc \
    cuda-nvtx \
    cuda-samples \
    cuda-target-environment \
    tegra-libraries-cuda \
    cudnn \
    libcublas \
    libcufft \
    libcurand \
    libcusolver \
    libcusparse \
    libnpp \
    libvisionworks \
    tegra-cmake-overrides \
    python3-pycuda \
    dhcpcd \
    iw \
    wpa-supplicant \
    wireless-regdb-static \
"
TOOLCHAIN_TARGET_TASK:remove = "target-sdk-provides-dummy"
IMAGE_LINGUAS = "en-us"
GLIBC_GENERATE_LOCALES = "en_US.UTF-8"
EOF
```

---

### Step 5. Build the Yocto image

```bash
. setup-env --machine jetson-nano-2gb-devkit --distro tegrademo build
bitbake demo-image-robotics
```

The rootfs will include ROS 1 Melodic and all necessary packages. The generated image can be found at:

```
${TOPDIR}/build/tmp/deploy/images/jetson-nano-2gb-devkit/
```

---

## Flashing the microSD card

Identify the microSD device by connecting it to the host PC:

```bash
lsblk
```

Typical output:

```
sdx
 |_sdx1
```

`x` can be letters like `a`, `b`, or `c`.  

Grant permissions to modify the boot configuration:

```bash
sudo chmod 777 /boot/extlinux/extlinux.conf
```

Extract and flash the image (adapt paths as needed):

```bash
mkdir ~/yocto-image
cd ~/yocto-image
tar xzvf ${TOPDIR}/build/tmp/deploy/images/jetson-nano-2gb-devkit/demo-image-robotics-tegraflash.tar.gz
sudo ./dosdcard.sh /dev/sdX -y
```

Replace `/dev/sdX` with the correct device identified by `lsblk`.

---

### Boot the system

Insert the microSD into the Jetson Nano and power it on. The NVIDIA logo will appear, followed by the kernel booting to the login prompt.

---

### References

* [ROS on Jetson Nano with Yocto](https://news.accelerationrobotics.com/ros-2-humble-in-nvidia-jetson-nano-with-yocto/)  
* [Yocto Project](https://www.yoctoproject.org/)  
* [Yocto Layer Index – Honister](https://layers.openembedded.org/layerindex/branch/honister/layers/?)

