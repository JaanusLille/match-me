import React from 'react';
import { Text } from '@react-three/drei';

const SceneText =  ({ visible = true }) => {
    return (
<group visible={visible}>
  <Text position={[0, 2.5, 0]} fontSize={0.36} color="#00ffff" anchorX="center" anchorY="middle">
    Energetic?
  </Text>

  <Text position={[1.5, 2.2, 0]} fontSize={0.32} color="#66ccff" anchorX="center" anchorY="middle">
    Creative?
  </Text>

  <Text position={[3.5, 2.0, 0]} fontSize={0.34} color="#99e6ff" anchorX="center" anchorY="middle">
    Diplomatic?
  </Text>

  <Text position={[1.2, 1.0, 0]} fontSize={0.30} color="#ccffff" anchorX="center" anchorY="middle">
    Honest?
  </Text>

  <Text position={[3.8, 0.5, 0]} fontSize={0.35} color="#00ccff" anchorX="center" anchorY="middle">
    Charismatic?
  </Text>

  <Text position={[2.5, 0.0, 0]} fontSize={0.33} color="#00e6e6" anchorX="center" anchorY="middle">
    Original?
  </Text>

  <Text position={[4.5, -0.8, 0]} fontSize={0.31} color="#33ffff" anchorX="center" anchorY="middle">
    Generous?
  </Text>

  <Text position={[1.0, -1.4, 0]} fontSize={0.29} color="#66ffff" anchorX="center" anchorY="middle">
    Adventurous?
  </Text>

  <Text position={[3.0, -2.0, 0]} fontSize={0.30} color="#80dfff" anchorX="center" anchorY="middle">
    Humoristic?
  </Text>

  <Text position={[2.5, -2.8, 0]} fontSize={0.28} color="#99ffff" anchorX="center" anchorY="middle">
    Organized?
  </Text>
</group>
    );
};

export default SceneText