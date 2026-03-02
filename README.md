## Project Sheet: Differential Robot Controlled via ROS

### 1️⃣ Project Name

Differential Robot Controlled via ROS with Encoders and BTS7960 Motors

### 2️⃣ Description

The robot uses two DC motors driven by BTS7960 drivers and rotary encoders. Control is done via `/cmd_vel` and wheel positions are published on `/encoder`.

### 3️⃣ Hardware Used

| Component         | Type / Reference          |
| ----------------- | ------------------------- |
| Microcontroller   | Arduino Mega 2560         |
| Motors            | 2 x DC with encoders      |
| Motor Drivers     | 2 x BTS7960               |
| Encoders          | 2 x rotary encoders       |
| ROS Communication | via USB with rosserial    |
| Power Supply      | 12V or according to motor |

### 4️⃣ Inputs and Outputs

**Inputs:**

* `/cmd_vel` (ROS Twist) : linear.x, angular.z
* Encoders: R\_enc (right), L\_enc (left)

**Outputs:**

* PWM signals to motors via BTS7960
* `/encoder` (ROS topic)
* Serial Monitor for debugging

### 5️⃣ Pin Connections

**Right Motor:** RPWM 5, LPWM 6

**Left Motor:** RPWM 9, LPWM 10

**Encoders:**

* Right: 19 (A), 18 (B)
* Left: 2 (A), 3 (B)

### 6️⃣ Program Logic

1. Read `/cmd_vel`
2. Calculate VR and VL
3. Apply PWM threshold
4. Send PWM to motors
5. Read encoders and publish `/encoder`

### 7️⃣ Additional Connections

* Arduino Mega → SBC (jetson nano): USB
* Motor power supply: 12V, common GND
* ROS: `rosserial`

### 8️⃣ Notes
- The encoder values are sent to ROS so that odometry can be calculated on the Jetson Nano
