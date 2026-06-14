import './RadarLogo.css';

export default function RadarLogo() {
  return (
    <div className="radar-icon">
      <div className="radar-sweep" />
      <div className="radar-ring radar-ring-1" />
      <div className="radar-ring radar-ring-2" />
      <div className="radar-line radar-line-h" />
      <div className="radar-line radar-line-v" />
      <div className="radar-center" />
    </div>
  );
}
