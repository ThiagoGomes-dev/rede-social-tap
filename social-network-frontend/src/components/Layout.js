import React from 'react';
import Navbar from './Navbar';
import TopNavbar from './TopNavbar';
import FriendsSidebar from './FriendsSidebar';
import './Layout.css';

const Layout = ({ children }) => {
  return (
    <div className="layout-container">
      {/* Navbar Superior Direito */}
      <TopNavbar />
      
      {/* Navbar Esquerda */}
      <div className="navbar-left">
        <Navbar />
      </div>
      
      {/* Conteúdo Central */}
      <div className="content-center">
        {children}
      </div>
      
      {/* Sidebar Direita - Amigos */}
      <div className="sidebar-right">
        <FriendsSidebar />
      </div>
    </div>
  );
};

export default Layout;