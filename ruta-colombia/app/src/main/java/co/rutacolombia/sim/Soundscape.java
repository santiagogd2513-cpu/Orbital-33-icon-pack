package co.rutacolombia.sim;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/** Procedural vehicle audio: no downloaded music or copyrighted samples. */
final class Soundscape {
    private static final int RATE = 48000, FRAMES = 960;
    private final AudioTrack track;
    private final short[] buffer = new short[FRAMES * 2];
    private volatile boolean running;
    private volatile double speed, rpm, throttle;
    private Thread worker;
    private double phase, windPhase, tyrePhase;
    private int noise = 0x13579bdf;
    Soundscape() {
        int min=AudioTrack.getMinBufferSize(RATE,AudioFormat.CHANNEL_OUT_STEREO,AudioFormat.ENCODING_PCM_16BIT);
        track=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build())
                .setBufferSizeInBytes(Math.max(min,FRAMES*4*4)).setTransferMode(AudioTrack.MODE_STREAM).build();
    }
    void start() { if(running)return; running=true;track.play();worker=new Thread(this::loop,"ruta-audio");worker.start(); }
    void update(Vehicle car) { speed=car.speed;rpm=car.rpm;throttle=car.throttle; }
    private void loop() {
        while(running) {
            double fundamental=Math.max(850,rpm)/60.0;
            double volume=.035+Math.min(.16,Math.abs(speed)/45*.11)+throttle*.07;
            for(int i=0;i<FRAMES;i++) {
                phase+=fundamental/RATE;windPhase+=(110+Math.abs(speed)*5)/RATE;tyrePhase+=(35+Math.abs(speed)*1.7)/RATE;
                double engine=(Math.sin(phase*Math.PI*2)*.55+Math.sin(phase*Math.PI*4)*.25+Math.sin(phase*Math.PI*6)*.12)*volume;
                double wind=(nextNoise()*.12+Math.sin(windPhase*Math.PI*2)*.03)*Math.min(.16,Math.abs(speed)/40*.11);
                double tyres=Math.sin(tyrePhase*Math.PI*2)*Math.min(.045,Math.abs(speed)/50*.04);
                buffer[i*2]=buffer[i*2+1]=(short)(Math.max(-.9,Math.min(.9,engine+wind+tyres))*32767);
            }
            track.write(buffer,0,buffer.length,AudioTrack.WRITE_BLOCKING);
        }
    }
    private double nextNoise() { noise=noise*1664525+1013904223;return ((noise>>>9)&0x7fffff)/4194304.0-1; }
    void stop() { running=false;if(worker!=null)try{worker.join(300);}catch(InterruptedException e){Thread.currentThread().interrupt();}try{track.pause();track.flush();}catch(IllegalStateException ignored){}track.release(); }
}
