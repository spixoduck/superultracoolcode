package org.firstinspires.ftc.teamcode.Autonomous;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.util.PoseHistory;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.drive.Constants;


@Autonomous(name="ParkRight")
public class parkright extends OpMode {
    public static Follower follower;

    static TelemetryManager telemetryM;
    private Path parkright;
    private Path backwards;
    FtcDashboard dashboard = FtcDashboard.getInstance();

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(
                telemetry,
                dashboard.getTelemetry()
        );
        //facing forward as in the hives
        parkright = new Path(new BezierLine(new Pose(0,0, Math.toRadians(90)), new Pose(24,0)));
        parkright.setConstantHeadingInterpolation(Math.toRadians(270));
        follower = Constants.createFollower(hardwareMap);
        PanelsConfigurables.INSTANCE.refreshClass(this);
        follower.setStartingPose(new Pose(0,0,Math.toRadians(270)));

        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();

    }


    /** This initializes the Follower and creates the forward and backward Paths. */
    @Override
    public void init_loop() {

        follower.update();
    }

    @Override
    public void start() {
        follower.activateAllPIDFs();

        follower.followPath(parkright);
    }

    @Override
    public void loop() {
        follower.update();
        telemetry.addData("x: ",follower.getPose().getX());
        telemetry.addData("y: ",follower.getPose().getY());
        telemetry.addData("heading: ",follower.getPose().getHeading());

//        if (!follower.isBusy()) {
//            follower.followPath(backwards);
//        }
        telemetry.update();
    }

}