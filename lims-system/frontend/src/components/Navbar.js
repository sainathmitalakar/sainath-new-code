import React, { useState } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import authService from '../services/authService';
import { formatRole } from '../utils/helpers';
import './Navbar.css';

const Navbar = () => {
  const navigate = useNavigate();
  const user = authService.getUser();
  const [isMenuOpen, setIsMenuOpen] = useState(false);

  const handleLogout = () => {
    authService.logout();
    navigate('/login');
  };

  const toggleMenu = () => {
    setIsMenuOpen(!isMenuOpen);
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <div className="navbar-brand">
          <span className="navbar-logo">LIMS</span>
        </div>

        <button className="navbar-toggle" onClick={toggleMenu}>
          <span></span>
          <span></span>
          <span></span>
        </button>

        <div className={`navbar-menu ${isMenuOpen ? 'active' : ''}`}>
          <div className="navbar-links">
            <NavLink to="/dashboard" className="nav-link" onClick={() => setIsMenuOpen(false)}>
              Dashboard
            </NavLink>
            <NavLink to="/patients" className="nav-link" onClick={() => setIsMenuOpen(false)}>
              Patients
            </NavLink>
            <NavLink to="/samples" className="nav-link" onClick={() => setIsMenuOpen(false)}>
              Samples
            </NavLink>
            <NavLink to="/tests" className="nav-link" onClick={() => setIsMenuOpen(false)}>
              Tests
            </NavLink>
            <NavLink to="/reports" className="nav-link" onClick={() => setIsMenuOpen(false)}>
              Reports
            </NavLink>
            {authService.hasRole('admin') && (
              <NavLink to="/users" className="nav-link" onClick={() => setIsMenuOpen(false)}>
                Users
              </NavLink>
            )}
          </div>

          <div className="navbar-user">
            <span className="user-info">
              <strong>{user?.full_name || user?.username}</strong>
              <span className="user-role">{formatRole(user?.role)}</span>
            </span>
            <button className="btn btn-secondary btn-small" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
