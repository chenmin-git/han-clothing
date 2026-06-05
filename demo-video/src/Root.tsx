import "./index.css";
import { Composition } from "remotion";
import scenes from "../full-demo-scenes.json";
import { HanfuDemo } from "./Composition";

const fps = 30;
const sceneSeconds = 4;

export const RemotionRoot: React.FC = () => {
  return (
    <>
      <Composition
        id="HanfuDemo"
        component={HanfuDemo}
        durationInFrames={scenes.length * sceneSeconds * fps}
        fps={fps}
        width={1280}
        height={720}
      />
    </>
  );
};
