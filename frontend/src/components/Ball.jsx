import React, { useRef } from 'react';
import { useFrame } from '@react-three/fiber';
import { useGLTF } from '@react-three/drei';

const Ball = (props) => {
    const ball = useGLTF('/meshes/ball.glb')
    const ballRef = useRef();

    useFrame(() => {
        if(ballRef.current) {
            ballRef.current.rotation.y += 0.005;
        }
    });

    return(
    <primitive
        object={ball.scene}
        ref={ballRef}
        position={[-3 ,-1,-2]}
        scale={[1.5,1.5,1.5]}
        {...props}
    />
    );
}

export default Ball;