import React, { useState, useEffect } from 'react';
import Navbar from './components/Navbar';
import Hero from './components/Hero';
import ItemGrid from './components/ItemGrid';
import ReportModal from './components/ReportModal';
import ClaimModal from './components/ClaimModal';
import ClaimsHub from './components/ClaimsHub';
import NotificationsModal from './components/NotificationsModal';
import AdminPanel from './components/AdminPanel';
import AuthModal from './components/AuthModal';
import { api } from './api';

export default function App() {
  // Authentication State
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('findit_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      localStorage.removeItem('findit_user');
      return null;
    }
  });

  // Navigation & View State
  const [activeTab, setActiveTab] = useState('lost'); // 'lost', 'found', 'claims', 'admin'

  // Data States
  const [lostItems, setLostItems] = useState([]);
  const [foundItems, setFoundItems] = useState([]);
  const [stats, setStats] = useState(null);
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [loading, setLoading] = useState(false);

  // Search & Filters
  const [searchKeyword, setSearchKeyword] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('');

  // Modals
  const [isAuthOpen, setIsAuthOpen] = useState(false);
  const [reportModal, setReportModal] = useState({ isOpen: false, type: 'LOST' });
  const [claimModal, setClaimModal] = useState({ isOpen: false, foundItem: null });
  const [isNotificationsOpen, setIsNotificationsOpen] = useState(false);

  // Load items
  const loadItems = async () => {
    setLoading(true);
    try {
      const [lost, found] = await Promise.all([
        api.searchLost({ keyword: searchKeyword, category: selectedCategory }),
        api.searchFound({ keyword: searchKeyword, category: selectedCategory }),
      ]);
      setLostItems(lost);
      setFoundItems(found);
    } catch (err) {
      console.error('Failed to load items:', err);
    } finally {
      setLoading(false);
    }
  };

  // Load stats
  const loadStats = async () => {
    try {
      const data = await api.getStats();
      setStats(data);
    } catch (e) {
      console.error('Stats error:', e);
    }
  };

  // Load notifications
  const loadNotifications = async () => {
    if (!user) return;
    try {
      const [list, countData] = await Promise.all([
        api.getNotifications(user.id),
        api.getUnreadCount(user.id),
      ]);
      setNotifications(list);
      setUnreadCount(countData.unreadCount || 0);
    } catch (e) {
      console.error('Notifications error:', e);
    }
  };

  useEffect(() => {
    loadItems();
  }, [searchKeyword, selectedCategory]);

  useEffect(() => {
    loadStats();
  }, []);

  useEffect(() => {
    if (user) {
      loadNotifications();
      const interval = setInterval(loadNotifications, 10000);
      return () => clearInterval(interval);
    } else {
      setNotifications([]);
      setUnreadCount(0);
    }
  }, [user]);

  // Auth Handlers
  const handleAuthSuccess = (userData) => {
    setUser(userData);
    localStorage.setItem('findit_user', JSON.stringify(userData));
    loadStats();
  };

  const handleLogout = () => {
    setUser(null);
    localStorage.removeItem('findit_user');
    setActiveTab('lost');
  };

  // Open Report Modal guard
  const handleOpenReport = (type) => {
    if (!user) {
      setIsAuthOpen(true);
      return;
    }
    setReportModal({ isOpen: true, type });
  };

  // Open Claim Modal guard
  const handleOpenClaim = (item) => {
    if (!user) {
      setIsAuthOpen(true);
      return;
    }
    setClaimModal({ isOpen: true, foundItem: item });
  };

  // Delete item
  const handleDeleteItem = async (id, type) => {
    if (!confirm('Are you sure you want to delete this report?')) return;
    try {
      if (type === 'LOST') {
        await api.deleteLost(id, user.id);
      } else {
        await api.deleteFound(id, user.id);
      }
      loadItems();
      loadStats();
    } catch (err) {
      alert(err.message || 'Failed to delete report.');
    }
  };

  return (
    <div className="min-h-screen flex flex-col bg-slate-50">
      
      {/* Navigation */}
      <Navbar
        user={user}
        onOpenAuth={() => setIsAuthOpen(true)}
        onLogout={handleLogout}
        unreadCount={unreadCount}
        onOpenNotifications={() => setIsNotificationsOpen(true)}
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        onOpenReport={handleOpenReport}
      />

      {/* Hero Section */}
      <Hero
        stats={stats}
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        onOpenReport={handleOpenReport}
      />

      {/* Main View Area */}
      <main className="flex-1">
        {activeTab === 'lost' && (
          <ItemGrid
            items={lostItems}
            type="LOST"
            loading={loading}
            searchKeyword={searchKeyword}
            setSearchKeyword={setSearchKeyword}
            selectedCategory={selectedCategory}
            setSelectedCategory={setSelectedCategory}
            onOpenClaim={handleOpenClaim}
            onDeleteItem={handleDeleteItem}
            user={user}
          />
        )}

        {activeTab === 'found' && (
          <ItemGrid
            items={foundItems}
            type="FOUND"
            loading={loading}
            searchKeyword={searchKeyword}
            setSearchKeyword={setSearchKeyword}
            selectedCategory={selectedCategory}
            setSelectedCategory={setSelectedCategory}
            onOpenClaim={handleOpenClaim}
            onDeleteItem={handleDeleteItem}
            user={user}
          />
        )}

        {activeTab === 'claims' && user && (
          <ClaimsHub
            user={user}
            onRefreshStats={() => {
              loadItems();
              loadStats();
            }}
          />
        )}

        {activeTab === 'admin' && user?.role === 'ADMIN' && (
          <AdminPanel
            user={user}
            onRefreshStats={loadStats}
          />
        )}
      </main>

      {/* Footer */}
      <footer className="bg-white border-t border-slate-200 py-6 mt-12 text-center text-xs text-slate-500 space-y-2">
        <p className="font-semibold text-slate-700">FindIt — Smart Lost & Found Management System</p>
        <p>Built with Java 21, Spring Boot, Spring Data JPA, MySQL & React</p>
      </footer>

      {/* Modals */}
      <AuthModal
        isOpen={isAuthOpen}
        onClose={() => setIsAuthOpen(false)}
        onAuthSuccess={handleAuthSuccess}
      />

      <ReportModal
        isOpen={reportModal.isOpen}
        type={reportModal.type}
        user={user}
        onClose={() => setReportModal({ isOpen: false, type: 'LOST' })}
        onReportSuccess={() => {
          loadItems();
          loadStats();
          if (user) loadNotifications();
        }}
      />

      <ClaimModal
        isOpen={claimModal.isOpen}
        foundItem={claimModal.foundItem}
        user={user}
        onClose={() => setClaimModal({ isOpen: false, foundItem: null })}
        onClaimSuccess={() => {
          loadItems();
          loadStats();
          if (user) loadNotifications();
          alert('Claim submitted successfully! You can track its verification status in My Activity & Claims.');
        }}
      />

      <NotificationsModal
        isOpen={isNotificationsOpen}
        onClose={() => setIsNotificationsOpen(false)}
        notifications={notifications}
        user={user}
        onRefresh={loadNotifications}
      />

    </div>
  );
}
