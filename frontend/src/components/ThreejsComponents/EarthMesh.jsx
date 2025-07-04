import React, { useRef } from 'react';
import { useFrame } from '@react-three/fiber';
import { useGLTF } from '@react-three/drei';

const EarthMesh = (props) => {
    const earthmesh = useGLTF('/meshes/earthmesh.glb')
    const earthRef = useRef();

    useFrame(() => {
        if(earthRef.current) {
            earthRef.current.rotation.y += 0.003;
        }
    });

    return(
    <primitive
        object={earthmesh.scene}
        ref={earthRef}
        position={[5 , 0,-2]}
        scale={[2, 2, 2]}
        {...props}
    />
    );
}

export default EarthMesh;