import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useWebSocket } from '../contexts/WebSocketContext';
import axios from 'axios';
import FriendRequests from './FriendRequests';
import './FriendsSidebar.css';

const FriendsSidebar = () => {
  const { user } = useAuth();
  const { connected } = useWebSocket();
  const navigate = useNavigate();
  const [friends, setFriends] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchFriends();
  }, []);

  const fetchFriends = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get('http://localhost:8081/api/users/friends', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      setFriends(response.data);
    } catch (error) {
      console.error('Erro ao carregar amigos:', error);
    } finally {
      setLoading(false);
    }
  };

  const openChat = (friendId) => {
    navigate(`/chat/${friendId}`);
  };

  return (
    <div className="friends-sidebar-container">
      {/* Solicitações de Amizade */}
      <FriendRequests onRequestAccepted={fetchFriends} />

      {/* Lista de Amigos */}
      <div className="friends-section">
        <h3>👥 Seus Amigos ({friends.length})</h3>
        
        {loading ? (
          <div className="loading-friends">
            <p>Carregando amigos...</p>
          </div>
        ) : friends.length === 0 ? (
          <div className="no-friends">
            <div className="empty-friends">
              <span className="empty-icon">👫</span>
              <p>Nenhum amigo ainda</p>
              <small>Use a busca para encontrar pessoas</small>
            </div>
          </div>
        ) : (
          <div className="friends-list">
            {friends.map(friend => (
              <div 
                key={friend.id} 
                className="friend-item"
                onClick={() => openChat(friend.id)}
                title={`Conversar com ${friend.nome}`}
              >
                <div className="friend-avatar">
                  {friend.fotoPerfil ? (
                    <img src={friend.fotoPerfil} alt={friend.nome} />
                  ) : (
                    <span>{friend.nome?.charAt(0).toUpperCase()}</span>
                  )}
                </div>
                <div className="friend-info">
                  <h4 className="friend-name">{friend.nome}</h4>
                  <p className="friend-username">@{friend.username}</p>
                  <p className="friend-status">
                    {connected ? (
                      <><span className="status-online">🟢</span> Online</>
                    ) : (
                      <><span className="status-offline">⚪</span> Offline</>
                    )}
                  </p>
                </div>
                <div className="chat-icon">💬</div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Footer da Sidebar */}
      <div className="sidebar-footer">
        <div className="user-info-mini">
          <div className="user-avatar-mini">
            {user?.nome?.charAt(0).toUpperCase()}
          </div>
          <div className="user-details-mini">
            <small><strong>{user?.nome}</strong></small>
            <small>@{user?.username}</small>
          </div>
        </div>
        <div className="connection-status">
          <span className={`status-indicator ${connected ? 'online' : 'offline'}`}>
            {connected ? '🟢 Online' : '🔴 Offline'}
          </span>
        </div>
      </div>
    </div>
  );
};

export default FriendsSidebar;