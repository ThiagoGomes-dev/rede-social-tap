import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useWebSocket } from '../contexts/WebSocketContext';
import './Navbar.css';

const Navbar = () => {
  const { connected } = useWebSocket();
  const location = useLocation();

  const isActiveRoute = (path) => {
    return location.pathname === path ? 'nav-link active' : 'nav-link';
  };

  return (
    <nav className="navbar sidebar">
      <div className="nav-container">
        <div className="nav-brand">
          <Link to="/" className="brand-link">
            <span className="brand-icon">🌐</span>
            <span className="brand-text">Social Network</span>
          </Link>
        </div>

        <div className="nav-menu">
          <Link to="/" className={isActiveRoute('/')}>
            <span className="nav-icon">🏠</span>
            Home
          </Link>
          
          <Link to="/search" className={isActiveRoute('/search')}>
            <span className="nav-icon">🔍</span>
            Buscar
          </Link>
          
          <Link to="/chat" className={isActiveRoute('/chat')}>
            <span className="nav-icon">💬</span>
            Chat
            {connected && <span className="online-indicator"></span>}
          </Link>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;