import React, { useRef } from 'react';
import { useFrame } from '@react-three/fiber';
import { useGLTF } from '@react-three/drei';

const Pencils = (props) => {
    const pencils = useGLTF('/meshes/pencils.glb')
    const pencilsRef = useRef();


    useFrame(() => {
        if(pencilsRef.current) {
            pencilsRef.current.rotation.y += 0.005;
        }
    });

    return(
        <primitive
            object={pencils.scene}
            ref={pencilsRef}
            position={[-5,0,0]}
            scale={[1.5,1.5,1.5]}
            {...props}
        />
        );
    }
    
    export default Pencils;