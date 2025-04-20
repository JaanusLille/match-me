import React, { useEffect, useRef, useState} from 'react';
import { Canvas, useLoader, useThree, useFrame } from '@react-three/fiber';
import { OrbitControls } from '@react-three/drei';
import { Suspense } from 'react';
import * as THREE from 'three';
import Heart from './ThreejsComponents/Heart';
import Ball from './ThreejsComponents/Ball';
import Pencils from './ThreejsComponents/Pencils';
import Text from './ThreejsComponents/Text';



const Background = () => {
    const { scene } = useThree();
    const texture = useLoader(THREE.TextureLoader, '/textures/2k_stars_milky_way.jpg');
  
    useEffect(() => {
      scene.background = texture;
    }, [texture, scene]);
  
    return null;
  };

  const CameraController = () => {
    const { camera } = useThree();
  
    useEffect(() => {
      // Set the camera position (x, y, z)
      camera.position.set(0, 0, 4.5); // higher and angled
      camera.lookAt(0, 0, 0); // look at the center of the scene
    }, [camera]);
  
    return null;
  };

  const EarthModel = ({ visible }) => {
    const texture = useLoader(THREE.TextureLoader, '/textures/2k_earth_daymap.jpg');
    const earthRef = useRef();
    const glowRef = useRef();

    // Tilt(23.5 degrees)
    useEffect(() => {
        if (earthRef.current) {
            earthRef.current.rotation.x = Math.PI / 180 * 23.5; // 23.5 degree tilt
        }
        }, []);

    useFrame(() => {
        if (earthRef.current) {
          earthRef.current.rotation.y += 0.002; // Adjust speed here
        }
      });

    return (
        <group visible={visible}>
        {/* Earth */}
        <mesh ref={earthRef} position={[-2, 0, 0]}>
          <icosahedronGeometry args={[2, 12]} />
          <meshStandardMaterial map={texture} />
        </mesh>
  
        {/* Glow */}
        <mesh ref={glowRef} position={[-2, 0, 0]}>
          <icosahedronGeometry args={[2.01, 12]} /> {/* Slightly larger */}
          <meshBasicMaterial 
            color="#00ffff" 
            transparent 
            opacity={0.2} 
            blending={THREE.AdditiveBlending} 
            side={THREE.BackSide} // Makes glow face outward
          />
        </mesh>
      </group>
    );
}

const Scene = ({ earthVisible, heartVisible, ballVisible, pencilsVisible, textVisible }) => {
    return (
      <div style={{
        position: 'fixed',
        top: 0,
        left: 0,
        width: '100vw',
        height: '100vh',
        zIndex: -1,
      }}>
        <Canvas>
          <ambientLight intensity={0.8} />
          <directionalLight position={[-10, 0.5, 12]} intensity={1.8} />
          <Suspense fallback={null}>
          <Heart visible={heartVisible} />
          <Ball visible={ballVisible} />
          <Pencils visible={pencilsVisible} />
          <Text visible={textVisible} />
          <EarthModel visible={earthVisible} />
            <Background />
            <CameraController />
            <OrbitControls />
          </Suspense>
        </Canvas>
      </div>
    );
  };

export default Scene