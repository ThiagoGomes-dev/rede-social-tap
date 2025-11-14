import React, { useState, useEffect, useCallback } from 'react';
import { useParams } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import axios from 'axios';
import { toast } from 'react-toastify';
import LoadingSpinner from './LoadingSpinner';
import './Profile.css';

const Profile = () => {
  const { userId } = useParams();
  const { user } = useAuth();
  const [profileUser, setProfileUser] = useState(null);
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isOwnProfile, setIsOwnProfile] = useState(false);

  const fetchProfile = useCallback(async () => {
    try {
      // Se não há userId na URL, é o próprio perfil
      if (!userId || userId === user?.id?.toString()) {
        setProfileUser(user);
        setIsOwnProfile(true);
      } else {
        const response = await axios.get(`/users/${userId}`);
        setProfileUser(response.data);
        setIsOwnProfile(false);
      }
      
      // Buscar posts do usuário
      const postsResponse = await axios.get(`/posts/user/${userId || user?.id}`);
      setPosts(postsResponse.data);
      
    } catch (error) {
      console.error('Erro ao carregar perfil:', error);
      toast.error('Erro ao carregar perfil');
    } finally {
      setLoading(false);
    }
  }, [userId, user]);

  useEffect(() => {
    fetchProfile();
  }, [fetchProfile]);

  if (loading) {
    return <LoadingSpinner />;
  }

  if (!profileUser) {
    return (
      <div className="profile-error">
        <h2>Usuário não encontrado</h2>
      </div>
    );
  }

  return (
    <div className="profile-container">
      <div className="profile-header">
        <div className="profile-cover">
          <div className="profile-avatar">
            {profileUser.fotoPerfil ? (
              <img src={profileUser.fotoPerfil} alt={profileUser.nome} />
            ) : (
              <span>{profileUser.nome?.charAt(0).toUpperCase()}</span>
            )}
          </div>
        </div>
        
        <div className="profile-info">
          <h1>{profileUser.nome}</h1>
          <p className="profile-email">@{profileUser.email?.split('@')[0]}</p>
          {profileUser.bio && <p className="profile-bio">{profileUser.bio}</p>}
          
          <div className="profile-stats">
            <div className="stat">
              <strong>{posts.length}</strong>
              <span>Posts</span>
            </div>
            <div className="stat">
              <strong>0</strong>
              <span>Amigos</span>
            </div>
            <div className="stat">
              <strong>0</strong>
              <span>Curtidas</span>
            </div>
          </div>

          {!isOwnProfile && (
            <div className="profile-actions">
              <button className="btn-friend">
                👥 Adicionar Amigo
              </button>
              <button className="btn-message">
                💬 Enviar Mensagem
              </button>
            </div>
          )}
        </div>
      </div>

      <div className="profile-content">
        <div className="profile-posts">
          <h2>📝 Posts ({posts.length})</h2>
          
          {posts.length === 0 ? (
            <div className="no-posts">
              <p>Nenhum post ainda.</p>
              {isOwnProfile && <p>Compartilhe algo interessante!</p>}
            </div>
          ) : (
            <div className="posts-list">
              {posts.map(post => (
                <div key={post.id} className="post-item">
                  <div className="post-content">
                    <p>{post.conteudo}</p>
                  </div>
                  <div className="post-meta">
                    <span>{new Date(post.criadoEm).toLocaleDateString()}</span>
                    <span>❤️ {post.curtidas || 0}</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Profile;