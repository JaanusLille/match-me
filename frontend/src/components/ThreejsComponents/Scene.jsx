import React, { useEffect, useRef, useState } from 'react';
import { Canvas, useLoader, useThree, useFrame } from '@react-three/fiber';
import { OrbitControls } from '@react-three/drei';
import { Suspense } from 'react';
import * as THREE from 'three';

import Heart from './Heart';
import Ball from './Ball';
import Pencils from './Pencils';
import Text from './Text';
import EarthMesh from './EarthMesh'; 
import ConnectTextMesh from './ConnectText';


const Background = () => {
  const { scene } = useThree();
  const texture = useLoader(THREE.TextureLoader, '/textures/image.jpg');

  useEffect(() => {
    scene.background = texture;
  }, [texture, scene]);

  return null;
};


const CameraController = () => {
  const { camera } = useThree();

  useEffect(() => {
    camera.position.set(0, 0, 5.5);
    camera.lookAt(0, 0, 0);
  }, [camera]);

  return null;
};

const Scene = ({ earthVisible, heartVisible, ballVisible, pencilsVisible, textVisible, connectTextVisible }) => {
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
        <ambientLight intensity={2} />
        <directionalLight position={[-200, 20, 200]} intensity={1.0} />
        <Suspense fallback={null}>
          <Heart visible={heartVisible} />
          <Ball visible={ballVisible} />
          <Pencils visible={pencilsVisible} />
          <Text visible={textVisible} />
          <ConnectTextMesh visible={connectTextVisible}/>

          <EarthMesh visible={earthVisible} />

          <Background />
          <CameraController />
          <OrbitControls />
        </Suspense>
      </Canvas>
    </div>
  );
};

export default Scene;