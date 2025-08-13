import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Home from './components/Home';
import Login from './components/Login';
import './App.css';

function App() {
  return (
    <Router>
      <Routes>
        <Route 
          path="/home" 
          element={
            <Home />
          } 
        />
        <Route 
          path="/login" 
          element={
            <Login />
          } 
        />
        <Route 
          path="/" 
          element={
            <Navigate to="/login" replace />
          } 
        />
      </Routes>
    </Router>
  );
}

export default App;
