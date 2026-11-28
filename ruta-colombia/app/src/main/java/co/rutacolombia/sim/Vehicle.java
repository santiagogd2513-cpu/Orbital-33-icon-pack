package co.rutacolombia.sim;

/** SI units. Smooth kinematic bicycle steering with a friction-limited force model. */
public final class Vehicle {
    public double x, z, yaw, speed, steer, rpm = 850, distance;
    public double yOffset, verticalSpeed;
    public int gear = 1;
    public boolean reverse, wet, airborne;
    public float throttle, brake, steering;
    public static final double MASS = 1680, WHEELBASE = 2.72;
    private static final double[] RATIOS = {0, 3.80, 2.20, 1.52, 1.12, .86};
    public Vehicle() { reset(); }
    public void reset() {
        x = Road.center(18) + 1.85; z = -18; yaw = Road.heading(18);
        speed = steer = distance = yOffset = verticalSpeed = 0; gear = 1; rpm = 850;
        reverse = false; airborne = false; clearInputs();
    }
    public void clearInputs() { throttle = brake = steering = 0; }
    public void toggleReverse() { if (Math.abs(speed) < .5) { reverse = !reverse; gear = 1; } }
    public boolean offRoad() { return Math.abs(x - Road.center(-z)) > 4.3; }
    public void step(double dt) {
        if (!(dt > 0) || dt > .05) throw new IllegalArgumentException("Use a fixed, small step");
        double gas = Math.max(0, Math.min(1, throttle)), stop = Math.max(0, Math.min(1, brake));
        // The buttons command a steering wheel angle.  The wheel and yaw both have
        // inertia, so releasing a button unwinds the turn instead of making a corner.
        double steerLimit = .58 / (1 + Math.abs(speed) / 42);
        double target = Math.max(-1, Math.min(1, steering)) * steerLimit;
        double steeringRate = Math.abs(target) > Math.abs(steer) ? 2.6 : 3.8;
        steer += Math.max(-steeringRate * dt, Math.min(steeringRate * dt, target - steer));
        double ratio = reverse ? 3.55 : RATIOS[gear];
        rpm = Math.max(850, Math.abs(speed) / .34 * ratio * 3.9 * 60 / (2 * Math.PI));
        if (!reverse) {
            if (rpm > 4400 && gear < 5) gear++;
            else if (rpm < 1500 && gear > 1) gear--;
            ratio = RATIOS[gear];
        }
        double torque = Math.max(100, 245 - Math.abs(rpm - 3100) * .035);
        double grip = offRoad() ? .48 : wet ? .65 : .95;
        double drive = Math.min(grip * MASS * 9.81, torque * ratio * 3.9 * .86 / .34) * gas;
        if (rpm > 6200) drive *= .1;
        if (reverse) drive = -drive;
        double sx = Math.sin(yaw), cz = -Math.cos(yaw);
        double grade = (Road.ground(x + sx, z + cz) - Road.ground(x - sx, z - cz)) / 2;
        double drag = .5 * 1.14 * .38 * 2.6 * speed * Math.abs(speed);
        double external = drive - drag - MASS * 9.81 * grade;
        double resistance = stop * grip * MASS * 9.81 + MASS * 9.81 * (offRoad() ? .055 : .014);
        double next = speed + external / MASS * dt;
        double dv = resistance / MASS * dt;
        speed = Math.abs(next) <= dv ? 0 : next - Math.signum(next) * dv;
        // Bicycle-model curvature.  Limit lateral acceleration continuously; the
        // previous angular-rate clamp produced visibly square, stepped corners.
        double yawRate = speed / WHEELBASE * Math.tan(steer);
        double lateralAcceleration = Math.abs(speed * yawRate);
        double maxLateralAcceleration = grip * 9.81 * .92;
        if (lateralAcceleration > maxLateralAcceleration && Math.abs(speed) > .2) {
            yawRate *= maxLateralAcceleration / lateralAcceleration;
        }
        yaw += yawRate * dt;
        double oldX=x, oldZ=z, oldGround=Road.ground(x,z);
        x += Math.sin(yaw) * speed * dt;
        z -= Math.cos(yaw) * speed * dt;
        // A small swept terrain test prevents tunnelling through steep off-road
        // faces at high speed. The road remains driveable; hillside impacts bleed
        // speed and leave the car on the last safe point.
        if (!airborne && offRoad() && Road.ground(x,z)-oldGround > 1.2) {
            x=oldX; z=oldZ; speed*=.22;
        }
        updateJump(dt);
        distance += Math.abs(speed) * dt;
        // Only the preview has an end. It stops the vehicle and offers a restart in the HUD.
        if (-z > Road.LENGTH - 15 || -z < 4) { speed = 0; throttle = 0; }
    }
    private void updateJump(double dt) {
        double ground = Road.ground(x, z);
        double ahead = Road.ground(x + Math.sin(yaw) * 4.5, z - Math.cos(yaw) * 4.5);
        if (!airborne && speed > 22 && ground - ahead > .25) {
            airborne = true;
            verticalSpeed = Math.min(13, Math.max(3.5, speed * .20 + (ground - ahead) * .65));
        }
        if (airborne) {
            yOffset += verticalSpeed * dt;
            verticalSpeed -= 9.81 * dt;
            if (yOffset <= 0 && verticalSpeed < 0) {
                yOffset = 0; verticalSpeed = 0; airborne = false;
            }
        } else { yOffset = 0; verticalSpeed = 0; }
    }
    public double worldY() { return Road.ground(x, z) + yOffset; }
}
