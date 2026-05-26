package com.example.particlecomplex.particles.base;

import com.example.particlecomplex.registry.ModParticleType;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.joml.Vector4i;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.joml.Math.clamp;

public class BaseParticleType extends ParticleType<BaseParticleType> implements ParticleOptions {


    private double rx;
    private double ry;
    private double rz;
    private int fps = 1;
    private Vector3d speed;
    private Vector4i color;
    private float diameter;
    private int lifetime;
    private String vecExpX;//速度
    private String vecExpY;
    private String vecExpZ;
    private List<Integer> entitiesID;
    private double centerX;
    private double centerY;
    private double centerZ;
    private String dynamicExp;
    private  double pitchX;
    private  double yawY;
    private  double rollZ;
    private static final Codec<Vector3d> VECTOR3D_CODEC = Codec.DOUBLE.listOf()
            .xmap(
                    list -> new Vector3d(list.get(0), list.get(1), list.get(2)),
                    vec -> List.of(vec.x, vec.y, vec.z)
            );

    private static final Codec<Vector4i> VECTOR4I_CODEC = Codec.INT.listOf()
            .xmap(
                    list -> new Vector4i(list.get(0), list.get(1), list.get(2), list.get(3)),
                    vec -> List.of(vec.x, vec.y, vec.z, vec.w)
            );



    public static final Deserializer<BaseParticleType> DESERIALIZER = new Deserializer<>() {
        @Override
        public @NotNull BaseParticleType fromCommand(@NotNull ParticleType<BaseParticleType> pParticleType, StringReader pReader) {
            return new BaseParticleType();
        }


        @Override
        public @NotNull BaseParticleType fromNetwork(@NotNull ParticleType<BaseParticleType> pParticleType, FriendlyByteBuf pBuffer) {
            final int MIN_COLOUR = 0;
            final int MAX_COLOUR = 255;
            double speedX = pBuffer.readDouble();
            double speedY = pBuffer.readDouble();
            double speedZ = pBuffer.readDouble();
            int red = clamp(pBuffer.readInt(), MIN_COLOUR, MAX_COLOUR);
            int green = clamp(pBuffer.readInt(), MIN_COLOUR, MAX_COLOUR);
            int blue = clamp(pBuffer.readInt(), MIN_COLOUR, MAX_COLOUR);
            int alpha = clamp(pBuffer.readInt(), 1, MAX_COLOUR);
            float diameter = pBuffer.readFloat();
            int lifetime = pBuffer.readInt();
            String vecExpX = pBuffer.readUtf();
            String vecExpY = pBuffer.readUtf();
            String vecExpZ = pBuffer.readUtf();
            double centerX = pBuffer.readDouble();
            double centerY = pBuffer.readDouble();
            double centerZ = pBuffer.readDouble();
            List<Integer> entitiesID = pBuffer.readIntIdList();
            int fps = pBuffer.readInt();
            String dynamicExp = pBuffer.readUtf();
            double rx = pBuffer.readDouble();
            double ry = pBuffer.readDouble();
            double rz = pBuffer.readDouble();
            double pitchX=pBuffer.readDouble();
            double yawY=pBuffer.readDouble();
            double rollZ=pBuffer.readDouble();
            return new BaseParticleType(new Vector3d(speedX, speedY, speedZ), new Vector4i(red, green, blue, alpha), diameter, lifetime, vecExpX, vecExpY, vecExpZ,new Vector3d(centerX,centerY,centerZ), entitiesID, fps, dynamicExp,new Vector3d(rx,ry,rz) ,pitchX,yawY,rollZ);
        }
    };


    public BaseParticleType(Vector3d speed, Vector4i color, float diameter, int lifetime, String vecExpX, String vecExpY, String vecExpZ,Vector3d centers, List<Integer> entitiesID, int fps, String dynamicExp, Vector3d rotation, double pitchX, double yawY, double rollZ) {

        super(true, DESERIALIZER);//控制粒子在人视线之外是否渲染(薛定谔的粒子
        this.speed = speed;
        this.color = color;
        this.diameter = diameter;
        this.lifetime = lifetime;
        this.vecExpX = vecExpX;
        this.vecExpY = vecExpY;
        this.vecExpZ = vecExpZ;
        this.centerX = centers.x;
        this.centerY = centers.y;
        this.centerZ = centers.z;
        this.entitiesID = entitiesID;
        this.fps = fps;
        this.dynamicExp = dynamicExp;
        this.rx = rotation.x;
        this.ry = rotation.y;
        this.rz = rotation.z;
        this.pitchX=pitchX;
        this.yawY=yawY;
        this.rollZ=rollZ;

    }

    //ININTIAL
    public BaseParticleType() {
        super(true, DESERIALIZER);
        this.speed = new Vector3d(0, 0, 0);
        this.color = new Vector4i(100, 100, 100, 255);
        this.diameter = 1;
        this.lifetime = 60;
        this.vecExpX = "0";
        this.vecExpY = "0";
        this.vecExpZ = "0";
        this.centerX = 0;
        this.centerY = 0;
        this.centerZ = 0;
        this.entitiesID = entitiesID != null ? entitiesID : new ArrayList<>();
        this.dynamicExp = "";
        this.pitchX=-1;
        this.yawY=-1;
        this.rollZ=-1;
    }



    @Override
    public @NotNull BaseParticleType getType() {
        return ModParticleType.EXAMPLE_PARTICLE_TYPE.get();
    }



    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        // 写入 speed
        buffer.writeDouble(this.speed.x);
        buffer.writeDouble(this.speed.y);
        buffer.writeDouble(this.speed.z);

        // 写入 color
        buffer.writeInt(this.color.x());
        buffer.writeInt(this.color.y());
        buffer.writeInt(this.color.z());
        buffer.writeInt(this.color.w());

        // 写入其他字段
        buffer.writeFloat(this.diameter);
        buffer.writeInt(this.lifetime);
        buffer.writeUtf(this.vecExpX);
        buffer.writeUtf(this.vecExpY);
        buffer.writeUtf(this.vecExpZ);

        // 写入 centers (Vector3d centerX, centerY, centerZ)
        buffer.writeDouble(this.centerX);
        buffer.writeDouble(this.centerY);
        buffer.writeDouble(this.centerZ);

        // entitiesID
        buffer.writeCollection(this.entitiesID, FriendlyByteBuf::writeInt);

        // fps
        buffer.writeInt(this.fps);

        // dynamicExp
        buffer.writeUtf(this.dynamicExp);

        // 写入 rotations (Vector3d rx, ry, rz)
        buffer.writeDouble(this.rx);
        buffer.writeDouble(this.ry);
        buffer.writeDouble(this.rz);

        // pitchX, yawY, rollZ
        buffer.writeDouble(this.pitchX);
        buffer.writeDouble(this.yawY);
        buffer.writeDouble(this.rollZ);
    }






    @Override
    public @NotNull String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %d %d %d %d %.2f %.2f %.2f %d",//
                this.getType(), diameter, color.x(), color.y(), color.z(), color.w(), speed.x(), speed.y(), speed.z(), lifetime) + "...andMore";
    }








    public BaseParticleType setDynamicExp(String dynamicExp) {
        String[] parts = dynamicExp.split(";");
        for (String part : parts) {
            // 去除前后空格
            String trimmedPart = part.trim();
            // 检查格式
            String regex = "^[^<\\-]+<-.*$";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(trimmedPart);
            if (!matcher.matches()) {
                // 如果有部分不符合格式，则抛出异常
                this.dynamicExp="t<-t";
                return this;
            }
        }
        this.dynamicExp = dynamicExp;

        return this;
    }
    public double[] getAngle(){
        return new  double[]{pitchX,yawY,rollZ};
    }
    public BaseParticleType setAngle(double pitchX, double yawY, double rollZ){
        this.pitchX=pitchX;
        this.yawY=yawY;
        this.rollZ=rollZ;
        return this;
    }

    public String getDynamicExp() {
        return this.dynamicExp;
    }


    public BaseParticleType setRotation(double rx, double ry, double rz) {
        this.rx = rx;
        this.ry = ry;
        this.rz = rz;
        return this;
    }

    public BaseParticleType setColor(Vector4i color) {
        int r = clamp(color.x, 0, 255);
        int g = clamp(color.y, 0, 255);
        int b = clamp(color.z, 0, 255);
        int a = color.w;
        this.color = new Vector4i(r, g, b, a);
        return this;
    }

    public BaseParticleType setSpeed(Vector3d speed) {
        this.speed = speed;
        return this;
    }

    public BaseParticleType setDiameter(float diameter) {
        this.diameter = diameter;
        return this;
    }

    public BaseParticleType setLifetime(int lifetime) {
        if (lifetime < 0) {
            throw new IllegalArgumentException("生命时长非负");
        }
        this.lifetime = lifetime;
        return this;
    }

    public BaseParticleType setEntitiesID(List<Integer> entitiesID) {
        this.entitiesID = entitiesID.stream().toList(); // 要+1才能用
        return this;
    }


    public BaseParticleType setVecExpX(String vecX) {
        this.vecExpX = vecX;
        return this;
    }

    public BaseParticleType setVecExpY(String vecY) {
        this.vecExpY = vecY;
        return this;
    }

    public BaseParticleType setVecExpZ(String vecZ) {
        this.vecExpZ = vecZ;
        return this;
    }



    public BaseParticleType setCenter(double centerX, double centerY, double centerZ) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.centerZ = centerZ;
        return this;
    }

    public BaseParticleType setFps(int   fps) {
        this.fps = fps;
        return this;
    }





    public double getRotationX() {
        return this.rx;
    }

    public double getRotationZ() {
        return this.rz;
    }

    public double getRotationY() {
        return this.ry;
    }

    public int getFps() {
        return this.fps;
    }

    public Vector3d getSpeed() {
        return speed;
    }

    public Vector4i getColor() {
        return color;
    }

    public float getDiameter() {
        return diameter;
    }

    public int getLifetime() {
        return lifetime;
    }

    public List<Double> getCenter() {
        return Arrays.asList(centerX, centerY, centerZ);
    }
    public double getCenterX(){
        return centerX;
    }
    public double getCenterY(){
        return centerY;
    }
    public double getCenterZ(){
        return centerZ;
    }

    public double getPitchX() {
        return pitchX;
    }

    public double getYawY() {
        return yawY;
    }

    public double getRollZ() {
        return rollZ;
    }
    public Vector3d getCenters(){
        return new Vector3d(centerX,centerY,centerZ);
    }
    public Vector3d getRotations(){
        return new Vector3d(rx,ry,rz);
    }
    public String getVecExpX() {
        return vecExpX;
    }

    public String getVecExpY() {
        return vecExpY;
    }

    public String getVecExpZ() {
        return vecExpZ;
    }


    public List<Integer> getEntitiesID() {
        return entitiesID;
    }



    @Override
    public @NotNull Codec<BaseParticleType> codec() {
        return RecordCodecBuilder.create(instance -> instance.group(
                VECTOR3D_CODEC.fieldOf("speed").forGetter(BaseParticleType::getSpeed),
                VECTOR4I_CODEC.fieldOf("color").forGetter(BaseParticleType::getColor),
                Codec.FLOAT.fieldOf("diameter").forGetter(BaseParticleType::getDiameter),
                Codec.INT.fieldOf("lifetime").forGetter(BaseParticleType::getLifetime),
                Codec.STRING.fieldOf("vecExpX").forGetter(BaseParticleType::getVecExpX),
                Codec.STRING.fieldOf("vecExpY").forGetter(BaseParticleType::getVecExpY),
                Codec.STRING.fieldOf("vecExpZ").forGetter(BaseParticleType::getVecExpZ),
                VECTOR3D_CODEC.fieldOf("centers").forGetter(BaseParticleType::getCenters),
                Codec.list(Codec.INT).fieldOf("entitiesID").forGetter(BaseParticleType::getEntitiesID),
                Codec.INT.fieldOf("fps").forGetter(BaseParticleType::getFps),
                Codec.STRING.fieldOf("dynamicExp").forGetter(BaseParticleType::getDynamicExp),
                VECTOR3D_CODEC.fieldOf("rotations").forGetter(BaseParticleType::getRotations),
                Codec.DOUBLE.fieldOf("pitchX").forGetter(BaseParticleType::getPitchX),
                Codec.DOUBLE.fieldOf("yawY").forGetter(BaseParticleType::getYawY),
                Codec.DOUBLE.fieldOf("rollZ").forGetter(BaseParticleType::getRollZ)
        ).apply(instance,BaseParticleType::new));
    }
}
