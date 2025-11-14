import React, { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import axios from 'axios';
import { toast } from 'react-toastify';
import LoadingSpinner from './LoadingSpinner';
import './Search.css';

const Search = () => {
  const { user } = useAuth();
  const [searchTerm, setSearchTerm] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [friends, setFriends] = useState([]);
  const [pendingRequests, setPendingRequests] = useState([]);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('search');

  useEffect(() => {
    fetchFriends();
    fetchPendingRequests();
  }, []);

  const fetchFriends = async () => {
    try {
      const response = await axios.get('/users/friends');
      setFriends(response.data);
    } catch (error) {
      console.error('Erro ao carregar amigos:', error);
    }
  };

  const fetchPendingRequests = async () => {
    try {
      const response = await axios.get('/friendship/pending');
      setPendingRequests(response.data);
    } catch (error) {
      console.error('Erro ao carregar solicitações pendentes:', error);
    }
  };

  const handleSearch = async () => {
    if (!searchTerm.trim()) {
      toast.warning('Digite algo para pesquisar!');
      return;
    }

    setLoading(true);
    try {
      const response = await axios.get(`/users/search?q=${encodeURIComponent(searchTerm)}`);
      // Filtrar o próprio usuário dos resultados
      const filteredResults = response.data.filter(u => u.id !== user?.id);
      setSearchResults(filteredResults);
      
      if (filteredResults.length === 0) {
        toast.info('Nenhum usuário encontrado');
      }
    } catch (error) {
      console.error('Erro na pesquisa:', error);
      toast.error('Erro ao pesquisar usuários');
      setSearchResults([]);
    } finally {
      setLoading(false);
    }
  };

  const handleKeyPress = (e) => {
    if (e.key === 'Enter') {
      handleSearch();
    }
  };

  const sendFriendRequest = async (userId) => {
    try {
      await axios.post(`/friendship/send/${userId}`);
      toast.success('Solicitação de amizade enviada!');
      
      // Atualizar a lista de resultados para mostrar que a solicitação foi enviada
      setSearchResults(prev => 
        prev.map(user => 
          user.id === userId 
            ? { ...user, friendRequestSent: true }
            : user
        )
      );
    } catch (error) {
      console.error('Erro ao enviar solicitação:', error);
      if (error.response?.status === 409) {
        toast.warning('Solicitação já enviada ou vocês já são amigos!');
      } else {
        toast.error('Erro ao enviar solicitação de amizade');
      }
    }
  };

  const acceptFriendRequest = async (requestId) => {
    try {
      await axios.post(`/friendship/accept/${requestId}`);
      toast.success('Solicitação aceita!');
      fetchFriends();
      fetchPendingRequests();
    } catch (error) {
      console.error('Erro ao aceitar solicitação:', error);
      toast.error('Erro ao aceitar solicitação');
    }
  };

  const rejectFriendRequest = async (requestId) => {
    try {
      await axios.post(`/friendship/reject/${requestId}`);
      toast.success('Solicitação rejeitada');
      fetchPendingRequests();
    } catch (error) {
      console.error('Erro ao rejeitar solicitação:', error);
      toast.error('Erro ao rejeitar solicitação');
    }
  };

  const removeFriend = async (friendId) => {
    if (!window.confirm('Tem certeza que deseja remover este amigo?')) {
      return;
    }

    try {
      await axios.delete(`/friendship/remove/${friendId}`);
      toast.success('Amigo removido');
      fetchFriends();
    } catch (error) {
      console.error('Erro ao remover amigo:', error);
      toast.error('Erro ao remover amigo');
    }
  };

  const getFriendshipStatus = (userId) => {
    if (friends.some(friend => friend.id === userId)) {
      return 'friends';
    }
    if (pendingRequests.some(req => req.sender?.id === userId)) {
      return 'pending-received';
    }
    // Verificar se há solicitação enviada (isso seria melhor vir da API)
    const result = searchResults.find(u => u.id === userId);
    if (result?.friendRequestSent) {
      return 'pending-sent';
    }
    return 'none';
  };

  const renderUserCard = (userItem, showActions = true) => {
    const friendshipStatus = getFriendshipStatus(userItem.id);
    
    return (
      <div key={userItem.id} className="user-card">
        <div className="user-info">
          <div className="user-avatar">
            {userItem.fotoPerfil ? (
              <img src={userItem.fotoPerfil} alt={userItem.nome} />
            ) : (
              <span>{userItem.nome?.charAt(0).toUpperCase()}</span>
            )}
          </div>
          <div className="user-details">
            <h4>{userItem.nome}</h4>
            <p>@{userItem.email?.split('@')[0]}</p>
            {userItem.bio && <p className="user-bio">{userItem.bio}</p>}
          </div>
        </div>
        
        {showActions && (
          <div className="user-actions">
            {friendshipStatus === 'none' && (
              <button 
                className="friend-btn add-friend"
                onClick={() => sendFriendRequest(userItem.id)}
              >
                <span>👥</span>
                Adicionar
              </button>
            )}
            
            {friendshipStatus === 'pending-sent' && (
              <button className="friend-btn pending" disabled>
                <span>⏳</span>
                Enviado
              </button>
            )}
            
            {friendshipStatus === 'friends' && (
              <button 
                className="friend-btn remove-friend"
                onClick={() => removeFriend(userItem.id)}
              >
                <span>❌</span>
                Remover
              </button>
            )}
          </div>
        )}
      </div>
    );
  };

  return (
    <div className="search-container">
      <div className="search-header">
        <h1>🔍 Encontrar Pessoas</h1>
        <p>Conecte-se com novos amigos e expanda sua rede social!</p>
      </div>

      <div className="search-tabs">
        <button 
          className={`tab-btn ${activeTab === 'search' ? 'active' : ''}`}
          onClick={() => setActiveTab('search')}
        >
          🔍 Pesquisar
        </button>
        <button 
          className={`tab-btn ${activeTab === 'requests' ? 'active' : ''}`}
          onClick={() => setActiveTab('requests')}
        >
          📨 Solicitações ({pendingRequests.length})
        </button>
        <button 
          className={`tab-btn ${activeTab === 'friends' ? 'active' : ''}`}
          onClick={() => setActiveTab('friends')}
        >
          👥 Amigos ({friends.length})
        </button>
      </div>

      <div className="search-content">
        {activeTab === 'search' && (
          <div className="search-tab">
            <div className="search-box">
              <div className="search-input-container">
                <input
                  type="text"
                  placeholder="Buscar por nome ou email..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  onKeyPress={handleKeyPress}
                  className="search-input"
                />
                <button 
                  className="search-btn"
                  onClick={handleSearch}
                  disabled={loading}
                >
                  {loading ? '🔄' : '🔍'}
                </button>
              </div>
            </div>

            <div className="search-results">
              {loading && <LoadingSpinner />}
              
              {!loading && searchResults.length > 0 && (
                <div className="results-section">
                  <h3>📋 Resultados da Pesquisa</h3>
                  <div className="users-grid">
                    {searchResults.map(user => renderUserCard(user))}
                  </div>
                </div>
              )}

              {!loading && searchResults.length === 0 && searchTerm && (
                <div className="no-results">
                  <div className="empty-state">
                    <span className="empty-icon">🔍</span>
                    <h3>Nenhum resultado encontrado</h3>
                    <p>Tente pesquisar com termos diferentes</p>
                  </div>
                </div>
              )}

              {!searchTerm && (
                <div className="search-tips">
                  <div className="tips-content">
                    <span className="tips-icon">💡</span>
                    <h3>Dicas de pesquisa</h3>
                    <ul>
                      <li>Digite o nome completo ou parcial</li>
                      <li>Use o email para encontrar alguém específico</li>
                      <li>Seja específico para melhores resultados</li>
                    </ul>
                  </div>
                </div>
              )}
            </div>
          </div>
        )}

        {activeTab === 'requests' && (
          <div className="requests-tab">
            <h3>📨 Solicitações de Amizade</h3>
            
            {pendingRequests.length === 0 ? (
              <div className="no-requests">
                <div className="empty-state">
                  <span className="empty-icon">📭</span>
                  <h4>Nenhuma solicitação pendente</h4>
                  <p>Você não tem solicitações de amizade no momento</p>
                </div>
              </div>
            ) : (
              <div className="requests-list">
                {pendingRequests.map(request => (
                  <div key={request.id} className="request-card">
                    <div className="user-info">
                      <div className="user-avatar">
                        {request.sender?.fotoPerfil ? (
                          <img src={request.sender.fotoPerfil} alt={request.sender.nome} />
                        ) : (
                          <span>{request.sender?.nome?.charAt(0).toUpperCase()}</span>
                        )}
                      </div>
                      <div className="user-details">
                        <h4>{request.sender?.nome}</h4>
                        <p>@{request.sender?.email?.split('@')[0]}</p>
                        <small>Enviado em {new Date(request.criadoEm).toLocaleDateString()}</small>
                      </div>
                    </div>
                    
                    <div className="request-actions">
                      <button 
                        className="request-btn accept"
                        onClick={() => acceptFriendRequest(request.id)}
                      >
                        <span>✅</span>
                        Aceitar
                      </button>
                      <button 
                        className="request-btn reject"
                        onClick={() => rejectFriendRequest(request.id)}
                      >
                        <span>❌</span>
                        Rejeitar
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {activeTab === 'friends' && (
          <div className="friends-tab">
            <h3>👥 Seus Amigos</h3>
            
            {friends.length === 0 ? (
              <div className="no-friends">
                <div className="empty-state">
                  <span className="empty-icon">👥</span>
                  <h4>Nenhum amigo ainda</h4>
                  <p>Use a aba de pesquisa para encontrar e adicionar amigos!</p>
                </div>
              </div>
            ) : (
              <div className="friends-grid">
                {friends.map(friend => renderUserCard(friend))}
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default Search;