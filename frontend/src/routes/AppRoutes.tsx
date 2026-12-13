import { Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { Avatar, Button, Dropdown, Layout, Menu, Space, Spin, Typography } from 'antd';
import { BellOutlined, BookOutlined, DashboardOutlined, FolderOpenOutlined, LogoutOutlined, TeamOutlined, UserOutlined, CalendarOutlined } from '@ant-design/icons';
import { HomePage } from '../pages/HomePage';
import { DashboardPage } from '../pages/DashboardPage';
import { ProfilePage } from '../pages/ProfilePage';
import { UsersPage } from '../pages/UsersPage';
import { ForgotPasswordPage } from '../pages/ForgotPasswordPage';
import { ProjectsPage } from '../pages/ProjectsPage';
import { PeriodsPage } from '../pages/PeriodsPage';
import { tokenStore, type UserProfile } from '../api/client';

const { Header, Sider, Content } = Layout;

function ProtectedLayout() {
  const navigate = useNavigate();
  const [user, setUser] = useState<UserProfile | null>(() => {
    const saved = localStorage.getItem('nckh.user');
    return saved ? JSON.parse(saved) as UserProfile : null;
  });
  const [checking, setChecking] = useState(true);

  useEffect(() => {
    const handleUnauthorized = () => {
      localStorage.removeItem('nckh.user');
      setUser(null);
      navigate('/', { replace: true });
    };
    window.addEventListener('nckh:unauthorized', handleUnauthorized);
    setChecking(false);
    return () => window.removeEventListener('nckh:unauthorized', handleUnauthorized);
  }, [navigate]);

  if (checking) return <div className="route-loading"><Spin size="large" /></div>;
  if (!tokenStore.getAccess() || !user) return <Navigate to="/" replace />;

  const roles = user.roles ?? [];
  const canManage = roles.includes('ADMIN') || roles.includes('QLKH');
  const menu = [
    { key: '/dashboard', icon: <DashboardOutlined />, label: 'Tổng quan' },
    { key: '/projects', icon: <FolderOpenOutlined />, label: 'Đề tài' },
    ...(roles.includes('ADMIN') || roles.includes('QLKH') ? [{ key: '/periods', icon: <CalendarOutlined />, label: 'Đợt đăng ký' }] : []),
    ...(canManage ? [{ key: '/users', icon: <TeamOutlined />, label: 'Người dùng' }] : []),
    { key: '/profile', icon: <UserOutlined />, label: 'Hồ sơ cá nhân' },
  ];

  function logout() {
    tokenStore.clear();
    localStorage.removeItem('nckh.user');
    navigate('/', { replace: true });
  }

  return (
    <Layout className="app-layout">
      <Sider breakpoint="lg" collapsedWidth="0" className="app-sider">
        <div className="app-brand"><span className="app-brand-icon"><BookOutlined /></span><span>UTE<span className="brand-dot">·</span>NCKH</span></div>
        <Typography.Text className="nav-caption">KHÔNG GIAN LÀM VIỆC</Typography.Text>
        <Menu theme="dark" mode="inline" selectedKeys={[window.location.pathname]} items={menu} onClick={({ key }) => navigate(key)} />
        <div className="sider-bottom"><div className="sider-status" /><span>Hệ thống đang hoạt động</span></div>
      </Sider>
      <Layout>
        <Header className="app-header">
          <div><Typography.Text className="header-overline">HỆ THỐNG QUẢN LÝ ĐỀ TÀI KH&amp;CN</Typography.Text><div className="header-title">Đại học Đà Nẵng · Trường ĐH Sư phạm Kỹ thuật</div></div>
          <Space size={18}>
            <Button type="text" aria-label="Thông báo" icon={<BellOutlined />} className="header-icon-button" />
            <Dropdown menu={{ items: [
              { key: 'profile', icon: <UserOutlined />, label: 'Hồ sơ cá nhân', onClick: () => navigate('/profile') },
              { type: 'divider' },
              { key: 'logout', icon: <LogoutOutlined />, label: 'Đăng xuất', onClick: logout },
            ] }} trigger={['click']}>
              <button className="user-menu"><Avatar>{user.hoTen?.slice(0, 1) ?? 'U'}</Avatar><span className="user-menu-name">{user.hoTen}<small>{roles.join(' · ')}</small></span></button>
            </Dropdown>
          </Space>
        </Header>
        <Content className="page-content">
          <Routes>
            <Route path="dashboard" element={<DashboardPage user={user} />} />
            <Route path="projects" element={<ProjectsPage user={user} />} />
            <Route path="periods" element={canManage ? <PeriodsPage /> : <Navigate to="/dashboard" replace />} />
            <Route path="profile" element={<ProfilePage onUpdate={(updated) => { localStorage.setItem('nckh.user', JSON.stringify(updated)); setUser(updated); }} />} />
            <Route path="users" element={canManage ? <UsersPage canCreate={roles.includes('ADMIN')} /> : <Navigate to="/dashboard" replace />} />
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  );
}

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/quen-mat-khau" element={<ForgotPasswordPage />} />
      <Route path="/*" element={<ProtectedLayout />} />
    </Routes>
  );
}
