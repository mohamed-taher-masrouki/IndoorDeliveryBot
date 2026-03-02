# 🤖 Autonomous Indoor Delivery Robot – ROS1 Melodic

## 📌 Project Description

This project aims to build an **autonomous indoor mobile robot** using **ROS1 Melodic** on **Jetson Nano (JetPack 4.6 / Ubuntu 18.04)**.
The system provides:

* **Map creation** using `gmapping`
* **Autonomous navigation** using `move_base`
* **Wheel odometry** via Arduino Mega
* **Localization** with AMCL if needed
* **Manual teleoperation** via keyboard

---

## 🛠️ Hardware Requirements

* **Jetson Nano 2GB** – main computing unit
* **RPLidar A1** – 360° Lidar sensor for mapping and navigation
* **Arduino Mega + wheel encoders** – for motor control and odometry
* **Motors + motor driver** – motion system
* **Battery pack** – power supply for the robot

---

## 💻 Software Requirements

* **Ubuntu 18.04** with JetPack 4.6
* **ROS1 Melodic**
* Required packages:

  * `gmapping`
  * `move_base`
  * `map_server`
  * `teleop_twist_keyboard`
  * `rosserial_python`
  * `rviz` for visualization

---

## 📂 Project Structure

```
ROS_WS/
├── src/
  ├── myrobot_description/    # URDF + robot model (created with SW2URDF from SolidWorks)
  ├── mapping/                # gmapping launch files
  ├── navstack_pub/           # move_base navigation stack
  ├── odom_pub/               # odometry publisher
  └── localization_data_pub/  # localization nodes (e.g. AMCL)
```

---

## 📦 Package Overview

| Package                     | Purpose                                        |
| --------------------------- | ---------------------------------------------- |
| **myrobot\_description**    | URDF robot model including sensors and frames  |
| **mapping**                 | Gmapping SLAM, map creation                    |
| **navstack\_pub**           | Move Base navigation stack + costmaps          |
| **odom\_pub**               | Publishes wheel odometry from Arduino encoders |
| **localization\_data\_pub** | Localization with AMCL or custom localization  |

---

## ⚙️ Installation & Build

### 1. Prepare Jetson Nano OS

Follow NVIDIA official guide to prepare Jetson Nano with JetPack 4.6 / Ubuntu 18.04:
[NVIDIA Jetson Nano Developer Guide](https://developer.nvidia.com/embedded/learn/get-started-jetson-nano-devkit#intro)

### 2. Install ROS1 Melodic

Follow official ROS Melodic guide for Ubuntu 18.04:
[ROS Melodic Installation Guide](https://wiki.ros.org/melodic/Installation/Ubuntu)

#### 2a. Source ROS environment globally

```bash
echo "source /opt/ros/melodic/setup.bash" >> ~/.bashrc
source ~/.bashrc
```

### 3. Create workspace and copy project

```bash
mkdir -p ~/ROS_WS/src
cd ~/ROS_WS/src

# Copy your project src folder from Drive or local folder into src/
```

### 4. Go to workspace root

```bash
cd ~/ROS_WS
```

### 5. Install dependencies

```bash
rosdep install --from-paths src --ignore-src -r -y
```

### 6. Build workspace

```bash
catkin_make
```

**Output:**

* `build/` → temporary build files
* `devel/` → environment and setup files

### 7. Source workspace

```bash
source devel/setup.bash
echo "source ~/ROS_WS/devel/setup.bash" >> ~/.bashrc
source ~/.bashrc
```

---

## ▶️ How to Run

### 🗺️ 1. Create the Map (SLAM with Gmapping)

1. **Launch the mapping file**:

```bash
roslaunch mybot_nav mapping.launch
```

2. **Open RViz** to visualize the map and robot:

```bash
rviz
```

* Add Display type: `Map` to show the map
* Add Display type: `LaserScan` to see Lidar points
* Add Display type: `TF` to view the frames

3. **Manual robot control** (second terminal):

```bash
rosrun teleop_twist_keyboard teleop_twist_keyboard.py
```

* Use `i`, `j`, `l`, `k` to move forward, left, right, backward
* Goal: cover the entire environment to create a complete map

4. **Save the map after completion**:

```bash
rosrun map_server map_saver -f ~/ROS_WS/maps/my_home
```

Generates:

* `~/ROS_WS/maps/my_home.pgm` → map image
* `~/ROS_WS/maps/my_home.yaml` → map coordinates

---

### 🖥️ 2. Using RViz on PC (Remote Visualization)

For better visualization, **run RViz directly on your PC** while the Jetson Nano handles robot computation.

#### Steps to connect PC to Jetson Nano

1. **On Jetson Nano:**

```bash
export ROS_IP=<JETSON_IP>
```

2. **On PC:**

```bash
export ROS_MASTER_URI=http://<JETSON_IP>:11311
export ROS_IP=<PC_IP>
```

3. **Test connection**:

```bash
rostopic list   # on both Jetson and PC
```

4. **Run RViz on PC**:

```bash
rviz
```

* Add displays: `Map`, `LaserScan`, `TF`, `Pose`, `Goal`
* Set initial pose and navigation goals via 2D Pose Estimate & 2D Nav Goal

✅ Tips:

* PC and Jetson must be on the same network
* Firewall rules must allow ROS ports (11311 + ephemeral ports)

---

### 🧭 3. Autonomous Navigation

1. **Launch navigation stack**:

```bash
roslaunch navstack_pub navigation.launch
```

2. **Open RViz** (either Jetson or PC) and visualize:

* Map, LaserScan, TF, Pose, Goal

3. **Set initial pose & goals**:

* Click '2D Pose Estimate' → starting location
* Click '2D Nav Goal' → robot navigates automatically

4. **Topics to monitor**:

* `/map` → map data
* `/amcl_pose` → estimated robot pose
* `/move_base/goal` → navigation goal
* `/scan` → Lidar data

---

## 📌 Notes

* Start the robot near the pose used during mapping
* Ensure Lidar, odometry, and TF frames are correctly published
* Costmaps and planners are configured in `navstack_pub/param/`

---
