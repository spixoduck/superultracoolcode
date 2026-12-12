package org.firstinspires.ftc.teamcode.Mechanisms;

import com.acmerobotics.dashboard.config.Config;
import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

@Configurable
@Config
public class Transfer {
    private DcMotor intake, transfer;

    public static double intakeSpeed = 0.8;

    public void init(HardwareMap hm){
        transfer = hm.get(DcMotor.class,"trans");
        intake = hm.get(DcMotor.class,"int");
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);// use these if necessary
        //motor2.setDirection(DcMotorSimple.Direction.REVERSE);
    }
    public void intakeIn(){
        intake.setPower(1);
    }
    public void in(){
        intake.setPower(intakeSpeed);
        transfer.setPower(intakeSpeed);
    }
    public void out(){
        intake.setPower(-intakeSpeed);
        transfer.setPower(-intakeSpeed);
    }
    public void stop(){
        intake.setPower(0);
        transfer.setPower(0);
    }
}
