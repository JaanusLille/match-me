import React, { useRef, useEffect } from 'react';
import { useFrame } from '@react-three/fiber';
import { useGLTF } from '@react-three/drei';
import * as THREE from 'three';

const Heart = (props) => {
    const { scene } = useGLTF('/meshes/heart3.glb');
    const heartRef = useRef();
    const clockRef = useRef(new THREE.Clock());

    useEffect(() => {
        scene.traverse((child) => {
            if (child.isMesh) {
                child.material = new THREE.MeshStandardMaterial({
                    color: 0xff0000,
                    metalness: 0.7,
                    roughness: 0.5,
                    envMapIntensity: 1.5,
                });
                child.castShadow = true;
                child.receiveShadow = true;
            }
        });
    }, [scene]);

    useFrame(() => {
        if (heartRef.current) {
            heartRef.current.rotation.y += 0.002;

            const time = clockRef.current.getElapsedTime();
            const bpm = 45; // Average human heart rate
            const beatDuration = 60 / bpm; // seconds per beat
            const t = time % beatDuration;

            // Double pulse: first quick strong beat, second lighter
            let scale = 1;
            if (t < beatDuration * 0.2) {
                // First sharp pulse
                scale += Math.exp(-30 * t) * 0.15;
            } else if (t < beatDuration * 0.4) {
                // Second smaller pulse
                const t2 = t - beatDuration * 0.2;
                scale += Math.exp(-30 * t2) * 0.02;
            }

            heartRef.current.scale.set(scale, scale, scale);
        }
    });

    return (
        <primitive
            object={scene}
            ref={heartRef}
            position={[4.5, 0, -1]}
            scale={[1, 1, 1]}
            {...props}
        />
    );
};

export default Heart;
