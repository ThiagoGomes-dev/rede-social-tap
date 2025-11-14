import React, { useState, useEffect } from 'react';
import { useAuth } from '../contexts/AuthContext';
import { useWebSocket } from '../contexts/WebSocketContext';
import axios from 'axios';
import { toast } from 'react-toastify';
import LoadingSpinner from './LoadingSpinner';
import PostForm from './PostForm';
import './Home.css';

const Home = () => {
  const { user } = useAuth();
  const { connected } = useWebSocket();
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchPosts();
  }, []);

  const fetchPosts = async () => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.get('http://localhost:8081/api/posts/feed', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      setPosts(response.data);
    } catch (error) {
      console.error('Erro ao carregar posts:', error);
      toast.error('Erro ao carregar feed');
    } finally {
      setLoading(false);
    }
  };

  const handlePostCreated = (newPost) => {
    setPosts(prev => [newPost, ...prev]);
    fetchPosts(); // Recarrega todos os posts para manter sincronizado
  };

  const handleLikePost = async (postId) => {
    try {
      const token = localStorage.getItem('token');
      const response = await axios.post(
        `http://localhost:8081/api/posts/${postId}/like`, 
        {}, 
        {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        }
      );
      
      setPosts(prev => prev.map(post => 
        post.id === postId 
          ? { ...post, curtidas: response.data.curtidas, jaFezCurtida: response.data.jaFezCurtida }
          : post
      ));
    } catch (error) {
      console.error('Erro ao curtir post:', error);
      toast.error('Erro ao curtir post');
    }
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffInHours = Math.floor((now - date) / (1000 * 60 * 60));
    
    if (diffInHours < 1) {
      const diffInMinutes = Math.floor((now - date) / (1000 * 60));
      return `${diffInMinutes}m`;
    } else if (diffInHours < 24) {
      return `${diffInHours}h`;
    } else {
      const diffInDays = Math.floor(diffInHours / 24);
      return `${diffInDays}d`;
    }
  };

  if (loading) {
    return <LoadingSpinner />;
  }

  return (
    <div className="home-container">
      <div className="home-content">
        {/* Feed Central */}
        <div className="main-feed">
          <div className="welcome-header">
            <h1>Bem-vindo, {user?.nome}! 👋</h1>
            <span className={`connection-status ${connected ? 'connected' : 'disconnected'}`}>
              {connected ? '🟢 Online' : '🔴 Offline'}
            </span>
          </div>

          {/* Criar novo post */}
          <PostForm onPostCreated={handlePostCreated} />

          {/* Feed de posts */}
          <div className="posts-feed">
            <h2>📱 Feed de Posts</h2>
            
            {posts.length === 0 ? (
              <div className="no-posts">
                <div className="empty-state">
                  <span className="empty-icon">📝</span>
                  <h3>Nenhum post ainda</h3>
                  <p>Seja o primeiro a compartilhar algo!</p>
                </div>
              </div>
            ) : (
              posts.map(post => (
                <div key={post.id} className="post-card">
                  <div className="post-header">
                    <div className="post-user">
                      <div className="user-avatar">
                        {post.autor?.fotoPerfil ? (
                          <img src={post.autor.fotoPerfil} alt={post.autor.nome} />
                        ) : (
                          <span>{post.autor?.nome?.charAt(0).toUpperCase()}</span>
                        )}
                      </div>
                      <div className="user-info">
                        <h4>{post.autor?.nome}</h4>
                        <span className="post-time">{formatDate(post.criadoEm)}</span>
                      </div>
                    </div>
                  </div>

                  <div className="post-content">
                    <p>{post.conteudo}</p>
                  </div>

                  <div className="post-actions">
                    <button 
                      className={`like-btn ${post.jaFezCurtida ? 'liked' : ''}`}
                      onClick={() => handleLikePost(post.id)}
                    >
                      {post.jaFezCurtida ? '❤️' : '🤍'} {post.curtidas || 0}
                    </button>
                    
                    <button className="comment-btn">
                      💬 Comentar
                    </button>
                    
                    <button className="share-btn">
                      📤 Compartilhar
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>

        {/* Sidebar de Amigos */}
        <div className="friends-sidebar">
          {/* Solicitações de Amizade */}
          <FriendRequests onRequestAccepted={fetchFriends} />

          <div className="friends-card">
            <h3>👥 Seus Amigos</h3>
            <div className="friends-list">
              {friends.length === 0 ? (
                <div className="no-friends">
                  <p>Nenhum amigo ainda</p>
                  <small>Vá para Buscar para encontrar pessoas</small>
                </div>
              ) : (
                friends.map(friend => (
                  <div 
                    key={friend.id} 
                    className="friend-item"
                    onClick={() => openChat(friend.id)}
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
                      <p className="friend-status">
                        {connected ? '🟢 Online' : '⚪ Offline'}
                      </p>
                    </div>
                    <div className="chat-icon">💬</div>
                  </div>
                ))
              )}
            </div>
          </div>


        </div>
      </div>
    </div>
  );
};

export default Home;