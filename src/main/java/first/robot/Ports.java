package first.robot;

import com.ctre.phoenix6.CANBus;
import org.wpilib.hardware.bus.CANPort;

/**
* Where every device is plugged in.
* If a wire moves, this is the only file to change.
*/
public final class Ports {
// ---- CAN buses ----
// Systemcore has five CAN ports, S0 to S4. Our bench motor is plugged into S0.
public static final CANBus CAN_BUS = new CANBus(CANPort.CAN_S0);
// ---- CAN IDs (set each one in Phoenix Tuner X) ----
public static final int BENCH_MOTOR = 1;
}
