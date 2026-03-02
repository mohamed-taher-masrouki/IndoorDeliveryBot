#include <ros.h>
#include <geometry_msgs/Point32.h> // For sending encoder msg
#include <geometry_msgs/Twist.h>   // For cmd_vel subscription
#include <Encoder.h>               // Encoder library

// ----- BTS7960 Motor definitions ------------
// Right motor
#define R_RPWM 5
#define R_LPWM 6

// Left motor
#define L_RPWM 9
#define L_LPWM 10

// ------------- Encoder definitions ----------
Encoder R_enc(19, 18); // right motor encoder pins
Encoder L_enc(2, 3); // left motor encoder pins
long RoldPosition  = -999;
long LoldPosition  = -999;

// ----- Robot parameters definition ----------
#define L 0.34     // distance between wheels
#define R 0.0425   // wheel radius

// ----- Motors VARS --------------------------
float vel = 0.0;   // linear velocity
float omega = 0.0; // angular velocity
float VR, VL;

// ----- ROS setup ----------------------------
ros::NodeHandle nh;
geometry_msgs::Point32 Point_msg;
ros::Publisher enc_pub("/encoder", &Point_msg);

// ----- Motor control function ---------------
void setMotor(int rpwm, int lpwm, float speed) {
  int spd = constrain(abs(speed), 0, 255); // clamp to [0..255]

  if (speed > 0) { // Forward
    analogWrite(rpwm, spd);
    analogWrite(lpwm, 0);
  } 
  else if (speed < 0) { // Backward
    analogWrite(rpwm, 0);
    analogWrite(lpwm, spd);
  } 
  else { // Stop
    analogWrite(rpwm, 0);
    analogWrite(lpwm, 0);
  }
}

// ----- ROS subscriber callback --------------
void motors_cb(const geometry_msgs::Twist& msg) {
  vel   = msg.linear.x;    
  omega = msg.angular.z;  
  
  // differential drive kinematics
  VR = (2 * vel + omega * L) / (2 * R); 
  VL = (2 * vel - omega * L) / (2 * R); 

  // Scale to PWM range (0..255)
  VR = constrain(VR * 10, -255, 255); 
  VL = constrain(VL * 10, -255, 255); 

  // ---- ✅ Threshold ضد deadband ----
  int minPWM = 110;  // أقل قيمة PWM تتحرك عندها العجلة (جرب بين 60 و 90)

  if (VR > 0 && VR < minPWM) VR = minPWM;
  if (VR < 0 && VR > -minPWM) VR = -minPWM;

  if (VL > 0 && VL < minPWM) VL = minPWM;
  if (VL < 0 && VL > -minPWM) VL = -minPWM;

  // Send to motors
  setMotor(R_RPWM, R_LPWM, VR);
  setMotor(L_RPWM, L_LPWM, VL);
}

ros::Subscriber<geometry_msgs::Twist> sub("/cmd_vel", &motors_cb);

// ----- Setup --------------------------------
void setup() {
  Serial.begin(57600);

  // Motor pins
  pinMode(R_RPWM, OUTPUT);
  pinMode(R_LPWM, OUTPUT);
  pinMode(L_RPWM, OUTPUT);
  pinMode(L_LPWM, OUTPUT);

  // ROS setup
  nh.initNode();
  nh.advertise(enc_pub);  
  nh.subscribe(sub);      
}

// ----- Loop ---------------------------------
void loop() { 
  // Right Encoder
  long RnewPosition = R_enc.read();
  if (RnewPosition != RoldPosition) {
    RoldPosition = RnewPosition; 
    Serial.print("Right: ");
    Serial.println(RnewPosition);
  } 
  
  // Left Encoder
  long LnewPosition = L_enc.read();
  if (LnewPosition != LoldPosition) {
    LoldPosition = LnewPosition; 
    Serial.print("Left: ");
    Serial.println(LnewPosition);
  }  

  // Publish encoder values to ROS
  Point_msg.x = RnewPosition;
  Point_msg.y = LnewPosition;
  enc_pub.publish(&Point_msg);

  nh.spinOnce(); 
  delay(10);
}
