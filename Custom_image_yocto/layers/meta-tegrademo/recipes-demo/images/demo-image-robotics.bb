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


