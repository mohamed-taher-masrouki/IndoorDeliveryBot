#include <ros/ros.h>
#include <tf/transform_broadcaster.h>
#include <nav_msgs/Odometry.h>
#include <geometry_msgs/Point32.h>
#include <cmath>

#define R 0.0425    // wheel radius (m)
#define N 1960.0    // encoder ticks per revolution
#define L 0.34      // wheelbase (m)

class OdometryPublisher {
private:
    // Robot state variables
    double x, y, th;
    double vx, vy, vth;
    double Dc;
    
    // Encoder variables
    double RtickOld, RtickNew;
    double LtickOld, LtickNew;
    bool first_measurement;
    
    // ROS variables
    ros::NodeHandle nh;
    ros::Publisher odom_pub;
    ros::Subscriber enc_sub;
    tf::TransformBroadcaster tf_broadcaster;
    
    // Timing variables
    ros::Time last_time;
    ros::Duration max_time_diff;

public:
    OdometryPublisher() : 
        x(0.0), y(0.0), th(0.0),
        vx(0.0), vy(0.0), vth(0.0), Dc(0.0),
        RtickOld(0.0), RtickNew(0.0), 
        LtickOld(0.0), LtickNew(0.0),
        first_measurement(true),
        max_time_diff(0.1) // 100ms max time difference
    {
        odom_pub = nh.advertise<nav_msgs::Odometry>("odom", 50);
        enc_sub = nh.subscribe("/encoder", 1000, &OdometryPublisher::encoderCallback, this);
        last_time = ros::Time::now();
    }
    
    void encoderCallback(const geometry_msgs::Point32& msg) {
        ros::Time current_time = ros::Time::now();
        
        // Get encoder readings
        RtickNew = (double)msg.x;
        LtickNew = (double)msg.y;
        
        // Skip first measurement to initialize old values
        if (first_measurement) {
            RtickOld = RtickNew;
            LtickOld = LtickNew;
            last_time = current_time;
            first_measurement = false;
            return;
        }
        
        // Calculate time difference
        double dt = (current_time - last_time).toSec();
        
        // Skip if time difference is too small or too large
        if (dt < 0.001 || dt > max_time_diff.toSec()) {
            ROS_WARN_THROTTLE(1.0, "Invalid time difference: %f", dt);
            last_time = current_time;
            return;
        }
        
        // Calculate wheel distances
        double dR = (2.0 * M_PI * R * (RtickNew - RtickOld)) / N;  // right wheel
        double dL = (2.0 * M_PI * R * (LtickNew - LtickOld)) / N;  // left wheel
        
        // Calculate robot motion
        Dc = (dR + dL) / 2.0;  // center distance
        double dth = (dR - dL) / L;  // change in heading
        
        // Update pose
        x += Dc * cos(th + dth/2.0);  // Use average heading for better accuracy
        y += Dc * sin(th + dth/2.0);
        th += dth;
        
        // Normalize angle
        while (th > M_PI) th -= 2.0 * M_PI;
        while (th < -M_PI) th += 2.0 * M_PI;
        
        // Calculate velocities
        vx = Dc * cos(th) / dt;
        vy = Dc * sin(th) / dt;  // Should be close to zero for differential drive
        vth = dth / dt;
        
        // Publish odometry and transform
        publishOdometry(current_time);
        
        // Update for next iteration
        RtickOld = RtickNew;
        LtickOld = LtickNew;
        last_time = current_time;
    }
    
    void publishOdometry(const ros::Time& current_time) {
        // Create quaternion from yaw
        geometry_msgs::Quaternion odom_quat = tf::createQuaternionMsgFromYaw(th);
        
        // Publish transform
        geometry_msgs::TransformStamped odom_trans;
        odom_trans.header.stamp = current_time;
        odom_trans.header.frame_id = "odom";
        odom_trans.child_frame_id = "base_link";
        
        odom_trans.transform.translation.x = x;
        odom_trans.transform.translation.y = y;
        odom_trans.transform.translation.z = 0.0;
        odom_trans.transform.rotation = odom_quat;
        
        tf_broadcaster.sendTransform(odom_trans);
        
        // Create and publish odometry message
        nav_msgs::Odometry odom;
        odom.header.stamp = current_time;
        odom.header.frame_id = "odom";
        odom.child_frame_id = "base_link";
        
        // Position
        odom.pose.pose.position.x = x;
        odom.pose.pose.position.y = y;
        odom.pose.pose.position.z = 0.0;
        odom.pose.pose.orientation = odom_quat;
        
        // Velocity
        odom.twist.twist.linear.x = vx;
        odom.twist.twist.linear.y = vy;
        odom.twist.twist.linear.z = 0.0;
        odom.twist.twist.angular.x = 0.0;
        odom.twist.twist.angular.y = 0.0;
        odom.twist.twist.angular.z = vth;
        
        // Set pose covariance matrix (6x6 flattened to 36)
        for(int i = 0; i < 36; i++) {
            odom.pose.covariance[i] = 0.0;
        }
        
        // Pose covariance - adapt based on movement
        double pos_var = 0.01 + 0.01 * abs(vx);  // Increase uncertainty with speed
        double rot_var = 0.02 + 0.02 * abs(vth); // Increase uncertainty with rotation
        
        odom.pose.covariance[0]  = pos_var;    // x
        odom.pose.covariance[7]  = pos_var;    // y  
        odom.pose.covariance[14] = 0.01;       // z (fixed)
        odom.pose.covariance[21] = 0.05;       // roll (fixed)
        odom.pose.covariance[28] = 0.05;       // pitch (fixed)
        odom.pose.covariance[35] = rot_var;    // yaw
        
        // Set twist covariance matrix
        for(int i = 0; i < 36; i++) {
            odom.twist.covariance[i] = 0.0;
        }
        
        // Twist covariance
        double vel_var = 0.01 + 0.005 * abs(vx);  // Velocity uncertainty
        double ang_vel_var = 0.02 + 0.01 * abs(vth); // Angular velocity uncertainty
        
        odom.twist.covariance[0]  = vel_var;       // vx
        odom.twist.covariance[7]  = vel_var * 2;   // vy (higher for differential drive)
        odom.twist.covariance[14] = 0.01;          // vz
        odom.twist.covariance[21] = 0.05;          // angular x
        odom.twist.covariance[28] = 0.05;          // angular y
        odom.twist.covariance[35] = ang_vel_var;   // angular z
        
        odom_pub.publish(odom);
    }
    
    void spin() {
        ros::spin();
    }
};

int main(int argc, char** argv) {
    ros::init(argc, argv, "odometry_publisher");
    
    OdometryPublisher odom_publisher;
    
    ROS_INFO("Odometry publisher started");
    odom_publisher.spin();
    
    return 0;
}
