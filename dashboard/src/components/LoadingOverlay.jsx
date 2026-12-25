import { useEffect } from 'react';
import '../styles/LoadingOverlay.css';

const LoadingOverlay = ({ onComplete }) => {
  useEffect(() => {
    const timer = setTimeout(() => {
      onComplete();
    }, 2000); // Animation duration reduced from 3500ms

    return () => clearTimeout(timer);
  }, [onComplete]);

  return (
    <div className="overlay-backdrop">
      <div className="scanline"></div>
      <div className="overlay-content">
        <h2>INITIATING PUBLISHER MODE...</h2>
        <div className="loading-bar-container">
          <div className="loading-bar-fill"></div>
        </div>
      </div>
    </div>
  );
};

export default LoadingOverlay;
