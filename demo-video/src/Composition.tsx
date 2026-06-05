import {
  AbsoluteFill,
  Easing,
  Img,
  interpolate,
  Sequence,
  staticFile,
  useCurrentFrame,
  useVideoConfig,
} from "remotion";
import scenesJson from "../full-demo-scenes.json";
import captionsJson from "../full-demo-captions.json";

type Scene = {
  id: string;
  title: string;
  eyebrow: string;
  summary: string;
  image?: string;
  accent: string;
  stats: string[];
};

type Caption = {
  id: string;
  text: string;
};

const scenes = scenesJson as Scene[];
const captions = captionsJson as Caption[];
const captionById = new Map(captions.map((caption) => [caption.id, caption.text]));

const sceneSeconds = 4;

const colors = {
  ink: "#191511",
  paper: "#fff8ef",
  silk: "#b65324",
  cinnabar: "#9b3f12",
  jade: "#2e7568",
  gold: "#d8a84b",
  line: "rgba(155, 63, 18, 0.18)",
};

const fit = (value: number, input: [number, number], output: [number, number]) =>
  interpolate(value, input, output, {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: Easing.bezier(0.16, 1, 0.3, 1),
  });

const Backdrop: React.FC<{ accent: string }> = ({ accent }) => {
  return (
    <AbsoluteFill
      style={{
        background:
          "linear-gradient(135deg, #fffaf3 0%, #fbefe3 42%, #f1e2cf 100%)",
        overflow: "hidden",
        zIndex: 0,
      }}
    >
      <div
        style={{
          position: "absolute",
          inset: 0,
          backgroundImage:
            "linear-gradient(rgba(155,63,18,0.08) 1px, transparent 1px), linear-gradient(90deg, rgba(155,63,18,0.08) 1px, transparent 1px)",
          backgroundSize: "32px 32px",
          opacity: 0.72,
        }}
      />
      <div
        style={{
          position: "absolute",
          left: -180,
          top: -120,
          width: 520,
          height: 520,
          border: `72px solid ${accent}`,
          opacity: 0.08,
          transform: "rotate(18deg)",
        }}
      />
      <div
        style={{
          position: "absolute",
          right: -90,
          bottom: -160,
          width: 560,
          height: 420,
          border: `1px solid ${colors.line}`,
          background: "rgba(255, 255, 255, 0.36)",
          transform: "rotate(-8deg)",
        }}
      />
    </AbsoluteFill>
  );
};

const Architecture: React.FC<{ frame: number; scene: Scene }> = ({ frame, scene }) => {
  const opacity = fit(frame, [0, 22], [0.35, 1]);
  const y = fit(frame, [0, 24], [32, 0]);
  const nodes = ["Vue 前台", "Spring Boot API", "Sa-Token", "MyBatis-Plus", "MySQL"];

  return (
    <div
      style={{
        opacity,
        transform: `translateY(${y}px)`,
        position: "relative",
        zIndex: 1,
        width: "100%",
        height: "100%",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        padding: 56,
      }}
    >
      <div
        style={{
          display: "grid",
          gridTemplateColumns: "1.15fr 1fr",
          gap: 42,
          width: "100%",
          alignItems: "center",
        }}
      >
        <IntroText scene={scene} align="left" />
        <div
          style={{
            display: "flex",
            flexDirection: "column",
            gap: 14,
          }}
        >
          {nodes.map((node, index) => {
            const itemOpacity = fit(frame, [8 + index * 6, 24 + index * 6], [0, 1]);
            const itemX = fit(frame, [8 + index * 6, 24 + index * 6], [42, 0]);
            return (
              <div
                key={node}
                style={{
                  opacity: itemOpacity,
                  transform: `translateX(${itemX}px)`,
                  height: 70,
                  border: `2px solid ${index === 0 ? colors.silk : colors.line}`,
                  background: index === 0 ? "rgba(182, 83, 36, 0.1)" : "rgba(255,255,255,0.58)",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "space-between",
                  padding: "0 24px",
                  color: colors.ink,
                  fontSize: 26,
                  fontWeight: 700,
                  borderRadius: 6,
                  boxShadow: "0 18px 48px rgba(80, 43, 16, 0.08)",
                }}
              >
                <span>{node}</span>
                {index < nodes.length - 1 ? <span style={{ color: colors.cinnabar }}>→</span> : null}
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};

const IntroText: React.FC<{ scene: Scene; align?: "left" | "center" }> = ({
  scene,
  align = "center",
}) => {
  return (
    <div style={{ position: "relative", zIndex: 1, textAlign: align, color: colors.ink }}>
      <div
        style={{
          color: scene.accent,
          fontSize: 28,
          fontWeight: 700,
          marginBottom: 16,
        }}
      >
        {scene.eyebrow}
      </div>
      <div
        style={{
          fontSize: scene.title.length > 12 ? 56 : 68,
          lineHeight: 1.08,
          fontWeight: 900,
          letterSpacing: 0,
          marginBottom: 22,
        }}
      >
        {scene.title}
      </div>
      <div
        style={{
          fontSize: 28,
          lineHeight: 1.45,
          color: "#4b4038",
          maxWidth: align === "center" ? 780 : 620,
          margin: align === "center" ? "0 auto" : 0,
        }}
      >
        {scene.summary}
      </div>
    </div>
  );
};

const ScreenshotScene: React.FC<{ frame: number; scene: Scene }> = ({ frame, scene }) => {
  const enter = fit(frame, [0, 22], [0.35, 1]);
  const imageScale = fit(frame, [0, 95], [0.95, 1.02]);
  const imageX = fit(frame, [0, 24], [60, 0]);
  const panelX = fit(frame, [0, 26], [-52, 0]);

  return (
    <div
      style={{
        position: "absolute",
        inset: 0,
        zIndex: 1,
        display: "grid",
        gridTemplateColumns: "390px 1fr",
        gap: 30,
        padding: "48px 54px",
        color: colors.ink,
      }}
    >
      <div
        style={{
          opacity: enter,
          transform: `translateX(${panelX}px)`,
          display: "flex",
          flexDirection: "column",
          justifyContent: "center",
        }}
      >
        <div
          style={{
            color: scene.accent,
            fontSize: 24,
            fontWeight: 800,
            marginBottom: 18,
          }}
        >
          {scene.eyebrow}
        </div>
        <div
          style={{
            fontSize: scene.title.length > 10 ? 42 : 52,
            lineHeight: 1.12,
            fontWeight: 900,
            letterSpacing: 0,
            marginBottom: 22,
          }}
        >
          {scene.title}
        </div>
        <div
          style={{
            fontSize: 23,
            lineHeight: 1.5,
            color: "#4b4038",
            marginBottom: 30,
          }}
        >
          {scene.summary}
        </div>
        <div style={{ display: "flex", flexDirection: "column", gap: 12 }}>
          {scene.stats.map((stat, index) => (
            <div
              key={stat}
              style={{
                opacity: fit(frame, [18 + index * 6, 34 + index * 6], [0, 1]),
                transform: `translateY(${fit(frame, [18 + index * 6, 34 + index * 6], [18, 0])}px)`,
                borderLeft: `5px solid ${scene.accent}`,
                background: "rgba(255,255,255,0.56)",
                padding: "12px 16px",
                fontSize: 21,
                fontWeight: 700,
                borderRadius: 4,
                boxShadow: "0 14px 40px rgba(80, 43, 16, 0.08)",
              }}
            >
              {stat}
            </div>
          ))}
        </div>
      </div>

      <div
        style={{
          opacity: enter,
          transform: `translateX(${imageX}px) scale(${imageScale})`,
          alignSelf: "center",
          border: `2px solid ${scene.accent}`,
          borderRadius: 8,
          overflow: "hidden",
          background: "#fff",
          boxShadow: "0 34px 90px rgba(70, 32, 10, 0.22)",
        }}
      >
        {scene.image ? (
          <Img
            src={staticFile(`screenshots/${scene.image}`)}
            style={{
              width: 790,
              height: 548,
              display: "block",
              objectFit: "cover",
              objectPosition: "top center",
            }}
          />
        ) : null}
      </div>
    </div>
  );
};

const CaptionBar: React.FC<{ frame: number; scene: Scene }> = ({ frame, scene }) => {
  const { fps } = useVideoConfig();
  const sceneFrames = sceneSeconds * fps;
  const opacity = Math.min(fit(frame, [8, 22], [0, 1]), fit(frame, [sceneFrames - 18, sceneFrames], [1, 0]));
  const text = captionById.get(scene.id) || scene.summary;

  return (
    <div
      style={{
        position: "absolute",
        left: 72,
        right: 72,
        bottom: 28,
        zIndex: 2,
        opacity,
        background: "rgba(25, 21, 17, 0.78)",
        color: "#fffaf3",
        borderRadius: 6,
        padding: "14px 24px",
        fontSize: 24,
        lineHeight: 1.35,
        textAlign: "center",
        boxShadow: "0 12px 32px rgba(0,0,0,0.18)",
      }}
    >
      {text}
    </div>
  );
};

const SceneLayer: React.FC<{ scene: Scene }> = ({ scene }) => {
  const frame = useCurrentFrame();
  const localFrame = frame;
  const hasImage = Boolean(scene.image);

  return (
    <AbsoluteFill>
      <Backdrop accent={scene.accent} />
      {scene.id === "architecture" ? (
        <Architecture frame={localFrame} scene={scene} />
      ) : hasImage ? (
        <ScreenshotScene frame={localFrame} scene={scene} />
      ) : (
        <div
          style={{
            position: "relative",
            zIndex: 1,
            width: "100%",
            height: "100%",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            padding: 80,
          }}
        >
          <IntroText scene={scene} />
        </div>
      )}
      <CaptionBar frame={localFrame} scene={scene} />
    </AbsoluteFill>
  );
};

export const HanfuDemo: React.FC = () => {
  const { fps } = useVideoConfig();
  const sceneFrames = sceneSeconds * fps;

  return (
    <AbsoluteFill style={{ backgroundColor: colors.paper }}>
      {scenes.map((scene, index) => (
        <Sequence key={scene.id} from={index * sceneFrames} durationInFrames={sceneFrames}>
          <SceneLayer scene={scene} />
        </Sequence>
      ))}
    </AbsoluteFill>
  );
};
