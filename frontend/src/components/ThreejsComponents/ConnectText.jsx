import React, { useRef, useEffect } from 'react';
import { useGLTF } from '@react-three/drei';
import { a, useSpring } from '@react-spring/three';

const ConnectTextMesh = ({ visible = true, ...props }) => {
  const connectText = useGLTF('/meshes/ConnectText.glb');
  const connectRef = useRef();

  const { position, opacity } = useSpring({
    position: visible ? [2, -1.7, 0] : [20, -1.7, 0], // slide in from right (x=3 visible, x=20 offscreen)
    opacity: visible ? 1 : 0,
    config: { mass: 1, tension: 200, friction: 30 },
  });

  useEffect(() => {
    if (connectRef.current) {
      connectRef.current.rotation.x = Math.PI / 2; // 90 degrees
      connectRef.current.rotation.z = 0.15;
    }
  }, []);

  return (
    <a.primitive
      object={connectText.scene}
      ref={connectRef}
      position={position}
      scale={[1.2, 1.2, 1.2]}
      style={{ opacity }}
      {...props}
    />
  );
};

export default ConnectTextMesh;
