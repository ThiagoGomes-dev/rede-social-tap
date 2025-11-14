import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useWebSocket } from '../contexts/WebSocketContext';
import axios from 'axios';
import './TopNavbar.css';

const TopNavbar = () => {
  const { user, logout } = useAuth();
  const { notifications } = useWebSocket();
  const navigate = useNavigate();
  const [unreadCount, setUnreadCount] = useState(0);
  const [showNotifications, setShowNotifications] = useState(false);
  const [showUserMenu, setShowUserMenu] = useState(false);

  useEffect(() => {
    fetchUnreadCount();
  }, [notifications]);

  const fetchUnreadCount = async () => {
    try {
      const response = await axios.get('/notifications/unread/count');
      setUnreadCount(response.data.count);
    } catch (error) {
      console.error('Erro ao buscar notificações:', error);
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const handleOverlayClick = () => {
    setShowNotifications(false);
    setShowUserMenu(false);
  };

  return (
    <>
      {/* Overlay quando dropdowns estão abertos */}
      {(showNotifications || showUserMenu) && (
        <div className="top-navbar-overlay" onClick={handleOverlayClick}></div>
      )}
      
      <nav className="top-navbar">
        {/* Notificações */}
        <div className="top-notification-container">
          <button 
            className="top-notification-btn"
            onClick={() => setShowNotifications(!showNotifications)}
          >
            <span className="top-nav-icon">🔔</span>
            {unreadCount > 0 && (
              <span className="top-notification-badge">{unreadCount}</span>
            )}
          </button>

          {showNotifications && (
            <div className="top-notification-dropdown">
              <div className="top-dropdown-header">
                <h4>Notificações</h4>
              </div>
              <div className="top-notification-list">
                {notifications.length > 0 ? (
                  notifications.slice(0, 5).map((notification, index) => (
                    <div key={index} className="top-notification-item">
                      <div className="top-notification-content">
                        <h5>{notification.title}</h5>
                        <p>{notification.message}</p>
                        <small>{new Date(notification.createdAt).toLocaleString()}</small>
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="top-no-notifications">
                    <p>Nenhuma notificação</p>
                  </div>
                )}
              </div>
              <div className="top-dropdown-footer">
                <Link to="/notifications" onClick={() => setShowNotifications(false)}>
                  Ver todas
                </Link>
              </div>
            </div>
          )}
        </div>

        {/* Menu do usuário */}
        <div className="top-user-container">
          <button 
            className="top-user-btn"
            onClick={() => setShowUserMenu(!showUserMenu)}
          >
            <div className="top-user-avatar">
              {user?.fotoPerfil ? (
                <img src={user.fotoPerfil} alt={user.nome} />
              ) : (
                <span>{user?.nome?.charAt(0).toUpperCase()}</span>
              )}
            </div>
            <span className="top-dropdown-arrow">▼</span>
          </button>

          {showUserMenu && (
            <div className="top-user-dropdown">
              <div className="top-user-info">
                <div className="top-user-avatar-large">
                  {user?.fotoPerfil ? (
                    <img src={user.fotoPerfil} alt={user.nome} />
                  ) : (
                    <span>{user?.nome?.charAt(0).toUpperCase()}</span>
                  )}
                </div>
                <span className="top-user-name">{user?.nome}</span>
              </div>
              <hr className="top-dropdown-divider" />
              <Link 
                to={`/profile/${user?.id}`} 
                className="top-dropdown-item"
                onClick={() => setShowUserMenu(false)}
              >
                <span className="top-dropdown-icon">👤</span>
                Meu Perfil
              </Link>
              <Link 
                to="/settings" 
                className="top-dropdown-item"
                onClick={() => setShowUserMenu(false)}
              >
                <span className="top-dropdown-icon">⚙️</span>
                Configurações
              </Link>
              <hr className="top-dropdown-divider" />
              <button 
                className="top-dropdown-item top-logout-btn" 
                onClick={handleLogout}
              >
                <span className="top-dropdown-icon">🚪</span>
                Sair
              </button>
            </div>
          )}
        </div>
      </nav>
    </>
  );
};

export default TopNavbar;