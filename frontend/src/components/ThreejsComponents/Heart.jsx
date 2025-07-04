import React, { useRef, useEffect } from 'react';
import { useGLTF } from '@react-three/drei';
import { useFrame } from '@react-three/fiber';
import * as THREE from 'three';
import { a, useSpring } from '@react-spring/three';

const Heart = ({ visible = true, ...props }) => {
  const { scene } = useGLTF('/meshes/heart3.glb');
  const heartRef = useRef();
  const clockRef = useRef(new THREE.Clock());

  // Animate in from the right when `visible` becomes true
  const { position, opacity } = useSpring({
    position: visible ? [4.5, 0, -1] : [20, 0, -1], // move off screen right
    opacity: visible ? 1 : 0,
    config: { mass: 1, tension: 200, friction: 30 },
  });

  useEffect(() => {
    if (heartRef.current) {
      heartRef.current.rotation.y = 2.3;
    }

    scene.traverse((child) => {
      if (child.isMesh) {
        child.material = new THREE.MeshStandardMaterial({
          color: 0xff0000,
          metalness: 0.7,
          roughness: 0.5,
          envMapIntensity: 1.5,
          transparent: true,
          opacity: 1,
        });
        child.castShadow = true;
        child.receiveShadow = true;
      }
    });
  }, [scene]);

  useFrame(() => {
    if (heartRef.current) {
      const time = clockRef.current.getElapsedTime();
      const bpm = 55;
      const beatDuration = 60 / bpm;
      const t = time % beatDuration;

      let scale = 1;
      if (t < beatDuration * 0.2) {
        scale += Math.exp(-30 * t) * 0.15;
      } else if (t < beatDuration * 0.4) {
        const t2 = t - beatDuration * 0.2;
        scale += Math.exp(-30 * t2) * 0.02;
      }

      heartRef.current.scale.set(scale, scale, scale);
    }
  });

  return (
    <a.primitive
      object={scene}
      ref={heartRef}
      position={position}
      scale={[1, 1, 1]}
      {...props}
    />
  );
};

export default Heart;
