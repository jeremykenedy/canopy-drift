package com.jeremykenedy.canopydrift;
import java.util.Arrays;
public final class NatureWorldTest {
    private static int count(float[] mesh,int material) {
        int count=0;for(int i=11;i<mesh.length;i+=NatureWorld.STRIDE)if(mesh[i]==material)count++;
        return count;
    }
    private static void check(boolean condition,String message) {if(!condition)throw new AssertionError(message);}
    public static void main(String[] args) {
        for(boolean fall:new boolean[]{false,true}) {
            float[] baseline=new NatureWorld(fall,0,2,0,38,0).vertices();
            check(baseline.length%(NatureWorld.STRIDE*3)==0,"Incomplete triangle");
            check(baseline.length*4<24*1024*1024,"Scene exceeds the 24 MB vertex budget");
            for(float value:baseline)check(!Float.isInfinite(value)&&!Float.isNaN(value),"Invalid vertex");
            check(count(baseline,0)>0 && count(baseline,1)>0 && count(baseline,2)>0,"Missing forest geometry");
            check(count(baseline,6)==38*6,"Wrong independent leaf population");
            check(Arrays.equals(baseline,new NatureWorld(fall,0,2,0,38,0).vertices()),"Scene cannot be reproduced");
            float[] dense=new NatureWorld(fall,0,2,0,170,0).vertices();
            check(count(dense,6)==170*6,"Maximum density loses leaves");
            if(fall) {
                check(count(baseline,4)>0 && count(baseline,7)>0 && count(baseline,3)>0,"Missing waterfall water, pool or spray");
                float[] split=new NatureWorld(true,0,1,0,24,1).vertices();
                check(count(split,4)<count(baseline,4),"Split mode does not split water");
                check(!Arrays.equals(split,new NatureWorld(true,0,1,0,24,2).vertices()),"Terraces mode unchanged");
            } else {
                check(count(baseline,3)==0,"Forest unexpectedly has a river");
                check(count(new NatureWorld(false,1,2,0,38,0).vertices(),3)>0,"Riverside has no water");
                check(!Arrays.equals(baseline,new NatureWorld(false,0,0,2,38,0).vertices()),"Species and season have no visual effect");
            }
            System.out.println((fall?"Cascade":"Canopy")+" vertex memory "+baseline.length*4/1024+" KiB");
        }
        for(String[] row:SettingsValues.EXTRA) {
            for(String value:row[3].split("\\|"))check(SettingsValues.isSupported(row[0],value),"Rejected documented setting "+row[0]);
            check(!SettingsValues.isSupported(row[0],"invalid"),"Accepted invalid choice "+row[0]);
        }
    }
}
