package first.robot;

import com.ctre.phoenix6.signals.InvertedValue;

/**
* Every number we might want to change lives here,
* with a name that says what it is.
* Nothing in this file "does" anything. It only holds values.
*/
public final class Constants {

/** Settings for the driver's controller. */
public static final class OperatorConstants {
// The USB slot the controller uses in the Driver Station (0 = the first one)
    public static final int DRIVER_CONTROLLER_PORT = 0;
  }
  
  /**facts about the kraken x44 motor itself. */
public static final class KrakenX44 {
  //top speed with nothing attached, from the motor's spec sheet.
  public static final double FREE_SPEED_RPM = 7758;
  // the same speed in rotations per second.
  // (phoenix 6 measures speed in rotations per second.)
public static final double FREE_SPEED_RPS = FREE_SPEED_RPM / 60.0;
}

/** Settings for the one  Kraken x44 on the bench. */
public static final class BenchMotorConstants {
// which way is "forward".
// change to Clockwise_Positive if the motor spins the wrong way.
public static final InvertedValue INVERTED =
      InvertedValue.CounterClockwise_Positive;

// Current limits protect the motor, the wirinhg and the breaker.
public static final double STATOR_CURRENT_LIMIT_AMPS = 40;      
public static final double SUPPLY_CURRENT_LIMIT_AMPS = 30;    

// ---- Speed control (slot 0) ----
// kV: volts needed per rotation per second. 12 volts should give free speed.
public static final double VELOCITY_KV = 12.0 / KrakenX44.FREE_SPEED_RPS;
// kP: extra volts for each rotation per second we are too slow
public static final double VELOCITY_KP = 0.1;
// The speed the "set value" button asks for.
public static final double BUTTON_RPM = 1500;
// The number that shows on the dashboard when the robot code starts.
public static final double DEFAULT_DASHBOARD_RPM = 1000;
// Never let anyone ask for more than this from the dashboard.
public static final double MAX_RPM = 6000;


// ---- Position control (slot 1, Motion Magic) ----
// kP: volts for each rotation we are away from the target.
public static final double POSITION_KP = 5.0;
// kD: volts for each rotation per second of error, which damps overshoot.
public static final double POSITION_KD = 0.1;
// kV: same meaning as above. It helps the motor follow the planned motion.
public static final double POSITION_KV = 12.0 / KrakenX44.FREE_SPEED_RPS;

// Motion Magic plans a smooth move. These set how fast and how hard it moves.
public static final double CRUISE_VELOCITY_RPS = 20; // top speed during a move 
public static final double ACCELERATION_RPS_PER_SEC = 40; // how quickly 

// The position the 'set position' button goes to, in motor rotations.
public static final double BUTTON_ROTATIONS = 5.0;
// How close counts as "there", in rotations.
public static final double POSITION_TOLERANCE_ROTATIONS = 0.05;
// Never let anyone ask for a position past this from the dashboard.
public static final double MAX_ROTATIONS = 50.0;
  }
}