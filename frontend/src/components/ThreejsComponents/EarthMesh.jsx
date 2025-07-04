import React, { useRef } from 'react';
import { useFrame } from '@react-three/fiber';
import { useGLTF } from '@react-three/drei';
import { a, useSpring } from '@react-spring/three';

const EarthMesh = ({visible ,...props}) => {
    const earthmesh = useGLTF('/meshes/earthmesh.glb')
    const earthRef = useRef();

    const { position, opacity } = useSpring({
    position: visible ? [4.5, 0, -2] : [20, 0, -2], // move off screen right
    opacity: visible ? 1 : 0,
    config: { mass: 1, tension: 200, friction: 30 },
  });

    useFrame(() => {
        if(earthRef.current) {
            earthRef.current.rotation.y += 0.003;
        }
    });

    return(
    <a.primitive
        object={earthmesh.scene}
        ref={earthRef}
        position={position}
        scale={[2, 2, 2]}
        {...props}
    />
    );
}

export default EarthMesh;