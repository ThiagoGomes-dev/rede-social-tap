import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './FriendRequests.css';

const FriendRequests = ({ onRequestAccepted }) => {
  const [pendingRequests, setPendingRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchPendingRequests();
  }, []);

  const fetchPendingRequests = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get('http://localhost:8081/api/friendship/pending', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      setPendingRequests(response.data);
    } catch (error) {
      console.error('Erro ao carregar solicitações:', error);
      setError('Erro ao carregar solicitações de amizade');
    } finally {
      setLoading(false);
    }
  };

  const handleAcceptRequest = async (friendshipId) => {
    try {
      const token = localStorage.getItem('token');
      await axios.post(
        `http://localhost:8081/api/friendship/accept/${friendshipId}`, 
        {}, 
        {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        }
      );
      
      // Remover a solicitação da lista após aceitar
      setPendingRequests(prev => prev.filter(req => req.id !== friendshipId));
      alert('Solicitação de amizade aceita!');
      
      // Atualizar lista de amigos no componente pai
      if (onRequestAccepted) {
        onRequestAccepted();
      }
    } catch (error) {
      console.error('Erro ao aceitar solicitação:', error);
      alert('Erro ao aceitar solicitação de amizade');
    }
  };

  const handleRejectRequest = async (friendshipId) => {
    try {
      const token = localStorage.getItem('token');
      await axios.post(
        `http://localhost:8081/api/friendship/reject/${friendshipId}`, 
        {}, 
        {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        }
      );
      
      // Remover a solicitação da lista após rejeitar
      setPendingRequests(prev => prev.filter(req => req.id !== friendshipId));
      alert('Solicitação de amizade rejeitada');
    } catch (error) {
      console.error('Erro ao rejeitar solicitação:', error);
      alert('Erro ao rejeitar solicitação de amizade');
    }
  };

  if (loading) {
    return <div className="friend-requests-loading">Carregando solicitações...</div>;
  }

  return (
    <div className="friend-requests-container">
      <h3>🔔 Solicitações de Amizade</h3>
      
      {error && <div className="error-message">{error}</div>}
      
      {pendingRequests.length === 0 ? (
        <div className="no-requests">
          <p>😌 Nenhuma solicitação de amizade pendente</p>
        </div>
      ) : (
        <div className="requests-list">
          {pendingRequests.map(request => (
            <div key={request.id} className="request-card">
              <div className="request-info">
                <div className="user-avatar">
                  {request.sender.nome.charAt(0).toUpperCase()}
                </div>
                <div className="user-details">
                  <h4>{request.sender.nome}</h4>
                  <p>@{request.sender.username}</p>
                  <small className="request-date">
                    {new Date(request.criadoEm).toLocaleDateString('pt-BR')}
                  </small>
                </div>
              </div>
              
              <div className="request-actions">
                <button 
                  className="accept-btn"
                  onClick={() => handleAcceptRequest(request.id)}
                  title="Aceitar solicitação"
                >
                  ✅ Aceitar
                </button>
                <button 
                  className="reject-btn"
                  onClick={() => handleRejectRequest(request.id)}
                  title="Rejeitar solicitação"
                >
                  ❌ Rejeitar
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
      
      {pendingRequests.length > 0 && (
        <div className="requests-summary">
          <small>{pendingRequests.length} solicitação(ões) pendente(s)</small>
        </div>
      )}
    </div>
  );
};

export default FriendRequests;