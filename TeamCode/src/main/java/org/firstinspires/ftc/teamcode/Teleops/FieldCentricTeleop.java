package org.firstinspires.ftc.teamcode.Teleops;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.Pose;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.drive.Constants;

@TeleOp(name="Auto Aim testing fieldcentric")
@Config
public class FieldCentricTeleop extends OpMode {
    public static double kp=.004, ki, kd=.00036,kf, targetAngle,turretPos=0.5;
    FtcDashboard dashboard = FtcDashboard.getInstance();
    //Telemetry telemetry = dashboard.getTelemetry();
    DcMotor frontLeftMotor;
    DcMotor backLeftMotor;
    DcMotor frontRightMotor;
    DcMotor backRightMotor, launcher, intake,transfer;
    Servo servo1;
    Servo servo2;
    Follower follower;
    boolean julianA = false;
    IMU imu;
    double minPos=36;
    double maxPos=36;
    boolean autoAim = false, running=false;

    public static double turretZero = 0.5;
//    public boolean running = false;
//    public Launcher launcher = new Launcher();
//    public Transfer transfer = new Transfer();
//    public boolean julianA = false;
//    public boolean julianB = false;
    @Override
    public void init() {
        telemetry = new MultipleTelemetry(
                telemetry,
                dashboard.getTelemetry()
        );
        launcher = hardwareMap.get(DcMotorEx.class, "shoot");
        //launcher.setDirection(DcMotorSimple.Direction.REVERSE);
        intake = hardwareMap.get(DcMotor.class,"int");
        //intake.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer=hardwareMap.get(DcMotor.class,"trans");
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
        servo1 = hardwareMap.get(Servo.class,"Servo1");
        servo2 = hardwareMap.get(Servo.class,"Servo2");

        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(36,12,Math.toRadians(270)));
        frontLeftMotor = hardwareMap.dcMotor.get("fl");
        backLeftMotor = hardwareMap.dcMotor.get("bl");
        frontRightMotor = hardwareMap.dcMotor.get("fr");
        backRightMotor = hardwareMap.dcMotor.get("br");
        imu  = hardwareMap.get(IMU.class, "imu");
        frontRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backRightMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        // initializing IMU, can probably replace all of the IMU code with currentPosition.getHeading() but i wouldn't know how to reset heading for that so for teleop this is prolly better until I figure that out;
        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.BACKWARD));
        imu.initialize(parameters);

//        launcher.init(hardwareMap);
//        transfer.init(hardwareMap);
    }

    /*
     * Code to run REPEATEDLY after the driver hits INIT, but before they hit START
     */
    @Override
    public void init_loop() {

    }

    /*
     * Code to run ONCE when the driver hits START
     */
    @Override
    public void start() {

    }

    /*
     * Code to run REPEATEDLY after the driver hits START but before they hit STOP
     */
    @Override
    public void loop() {
        //setTurretPos(turretPos);
        Pose currentPose = follower.getPose();
        follower.update(); //updates the follower.  you: "no way say ong rn"
        double y = -gamepad1.left_stick_y;
        double x = gamepad1.left_stick_x;
        // resets the imu so you can manually set frame of reference or forwards backwards and such
        //now that I think about it putting this in our auto code would eliminate the need to reset the robot all the time
        if (gamepad1.a && !julianA) {
            julianA = true;
            if (!running) {
                //setLaunchSpeed(currentSpeed-pastSpeed,targetSpeed);
                launcher.setPower(1);
                running = true;
            } else {
                launcher.setPower(0);
                running = false;
            }
        }
        if (!gamepad1.a) {
            julianA = false;
        }
        if (gamepad1.options) {
            imu.resetYaw();
        }
        if (gamepad1.left_trigger > 0.5) {
            intake.setPower(1);
        } else {
            intake.setPower(0);
        }
        if (gamepad1.right_trigger > 0.5) {
            transfer.setPower(1);
        } else {
            transfer.setPower(0);
        }
        double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        //this is just the difference between our current heading and the heading we want (towards the goal) it's just a changeable variable for now for tuning purposes
        double servoTarget = setTurretPos(currentPose.getX(), currentPose.getY(), Math.toDegrees(currentPose.getHeading()), 36, 36);
        servo1.setPosition(servoTarget);
        servo2.setPosition(servoTarget);
//        if(targetAngle/(2*Math.PI)<.6&&targetAngle/(2*Math.PI)>0.4){
//            setTurretPos(targetAngle/(2*Math.PI));
//        }
        //setTurretPos(.53);
        double error = polarDistance(botHeading, targetAngle); //after testing replace targetAngle with Math.atan2(36-currentPosition.getY(),36-currentPosition.getX())
        //this is what the rotation component of the robot will be, it checks if autoAim is true or false and either makes it change due to player input or the PIDController
        double rx = /*autoAim ? rotationController.calculate(error)+kf :*/ gamepad1.right_stick_x; // this is a trick I learned from leetcode lmao
        //another way to write this is
        //if(autoAim)
        //    rx=val;
        //else
        //    rx=gamepad1.right_stick_x;

        double rotX = x * Math.cos(-botHeading) - y * Math.sin(-botHeading); //part of fieldcentric code. this is a rotation matrix, just rotates x and y so that they're the same no matter orientation of the robot
        double rotY = x * Math.sin(-botHeading) + y * Math.cos(-botHeading);

        rotX = rotX * 1.1;
        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rx), 1);
        double frontLeftPower = (rotY + rotX + rx) / denominator;
        double backLeftPower = (rotY - rotX + rx) / denominator;
        double frontRightPower = (rotY - rotX - rx) / denominator;
        double backRightPower = (rotY + rotX - rx) / denominator;
        frontLeftMotor.setPower(frontLeftPower);
        backLeftMotor.setPower(backLeftPower);
        frontRightMotor.setPower(frontRightPower);
        backRightMotor.setPower(backRightPower);
        autoAim = gamepad1.a;
        //telemetry to make sure our follower is giving us the right data.
        minPos = Math.min(currentPose.getX(), minPos);
        maxPos = Math.max(currentPose.getX(), maxPos);
        telemetry.addData("currentHeading", currentPose.getHeading());
        telemetry.addData("targetheading", targetAngle);
        telemetry.addData("currentPos", currentPose.getX() + ", " + currentPose.getY() + ", " + currentPose.getHeading());
        telemetry.update();
    }
    public double polarDistance(double angle1, double angle2){
        return Math.acos(Math.cos(angle1-angle2))*Math.signum(Math.sin(angle2-angle1));
    }
    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
    }
    public double setTurretPos(double x, double y, double heading, double targetX, double targetY){
        double gearRatio = 2.4;
        double servoRange = 300;
        heading = Math.atan2(Math.sin(heading),Math.cos(heading));
        double targetAngle = Math.atan2(targetY - y, targetX - x);

        double turretAngle = targetAngle - heading;

        turretAngle = Math.atan2(
                Math.sin(turretAngle),
                Math.cos(turretAngle)
        );

        double position = turretZero + Math.toDegrees(turretAngle) / (servoRange * gearRatio);

        return Math.max(0, Math.min(1, position));
    }
}