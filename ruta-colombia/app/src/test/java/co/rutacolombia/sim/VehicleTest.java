package co.rutacolombia.sim;
import org.junit.Test;
import static org.junit.Assert.*;
public class VehicleTest {
    private Vehicle flatCar() { Vehicle v = new Vehicle(); v.z = -500; v.x = Road.center(500) + 1.8; v.yaw = 0; return v; }
    @Test public void brakesDoNotInstantlyStopOrSelectReverse() {
        Vehicle v = flatCar(); v.speed = 22; v.brake = 1; v.step(1.0/120);
        assertTrue(v.speed > 21.7); assertFalse(v.reverse);
        for (int i=0;i<600;i++) v.step(1.0/120);
        assertEquals(0, v.speed, .001);
    }
    @Test public void wetSurfaceNeedsMoreStoppingDistance() {
        Vehicle a=flatCar(), b=flatCar(); a.speed=b.speed=20; a.brake=b.brake=1; b.wet=true;
        for(int i=0;i<600;i++) { a.step(1.0/120); b.step(1.0/120); }
        assertTrue(b.distance > a.distance * 1.12);
    }
    @Test public void directionCanOnlyChangeWhileStopped() {
        Vehicle v=flatCar(); v.speed=8; v.toggleReverse(); assertFalse(v.reverse);
        v.speed=0; v.toggleReverse(); assertTrue(v.reverse);
        v.throttle=1; for(int i=0;i<120;i++) v.step(1.0/120);
        assertTrue(v.speed < -1);
    }
    @Test public void steeringRemainsFiniteAndMovesCar() {
        Vehicle v=flatCar(); v.throttle=1; v.steering=.4f;
        for(int i=0;i<1200;i++) v.step(1.0/120);
        assertTrue(Double.isFinite(v.x)); assertTrue(Double.isFinite(v.yaw)); assertTrue(v.distance>10);
    }
    @Test public void steeringProducesContinuousCurvature() {
        Vehicle v=flatCar(); v.speed=12; v.steering=1;
        double previousYaw=v.yaw;
        double previousRate=0;
        for(int i=0;i<120;i++) {
            v.step(1.0/120);
            double rate=(v.yaw-previousYaw)/(1.0/120);
            assertTrue("yaw rate jumped", Math.abs(rate-previousRate)<1.4);
            previousRate=rate;previousYaw=v.yaw;
        }
        assertTrue(Math.abs(v.yaw)>0.1);
    }
    @Test public void pauseClearsAllControls() {
        Vehicle v=new Vehicle(); v.throttle=v.brake=v.steering=1; v.clearInputs();
        assertEquals(0, v.throttle, 0); assertEquals(0, v.brake, 0); assertEquals(0, v.steering, 0);
    }
    @Test public void physicsConvergesWhenStepIsHalved() {
        Vehicle a=flatCar(), b=flatCar(); a.throttle=b.throttle=.65f;
        for(int i=0;i<240;i++) a.step(1.0/120);
        for(int i=0;i<480;i++) b.step(1.0/240);
        assertEquals(a.speed,b.speed,.06); assertEquals(a.z,b.z,.1);
    }
    @Test public void crestLaunchesAndLandsWithoutStickingToRoad() {
        Vehicle v=flatCar(); v.speed=36;
        double crest=370;
        for(double s=40;s<2000;s+=.5) {
            if(Road.elevation(s)-Road.elevation(s+4.5)>.25) { crest=s; break; }
        }
        v.z=-crest; v.x=Road.center(crest)+1.8; v.yaw=Road.heading(crest);
        boolean sawAir=false;
        for(int i=0;i<600;i++) { v.step(1.0/120); sawAir|=v.airborne; }
        assertTrue("high-speed crest should launch",sawAir);
        assertFalse("vehicle should eventually land",v.airborne);
        assertEquals(0,v.yOffset,.001);
    }
}
