import React, { useRef } from 'react';
import { useFrame } from '@react-three/fiber';
import { useGLTF } from '@react-three/drei';

const Heart = (props) => {
    const heart  = useGLTF('/meshes/heart2.glb');
    const heartRef = useRef();

    useFrame(() => {
        if (heartRef.current) {
          heartRef.current.rotation.y += 0.01;
        }
      });

    return (
    <primitive 
        object={heart.scene} 
        ref={heartRef} 
        position={[4.5, 0, -1]} 
        scale={[1, 1, 1]} 
        {...props}
    />
    );
}


export default Heart;