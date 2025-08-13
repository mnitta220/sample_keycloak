import React, { useState } from "react";
import { useNavigate } from "react-router-dom";

const Home: React.FC = () => {
  const navigate = useNavigate();
  const [accessToken, setAccessToken] = useState("");

  const handleLogin = () => {
    // ログイン処理（ここでは単純にホーム画面に遷移）
    navigate("/login");
  };

  const handleGetToken = async () => {
    try {
      const response = await fetch("/api/auth/token", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          username: "basic_user",
          password: "basic_user",
        }),
      });

      if (response.ok) {
        const data = await response.json();
        console.log("トークン取得成功:", data);
        
        // JWTトークンをデコードして内容を確認
        const tokenParts = data.access_token.split('.');
        if (tokenParts.length === 3) {
          try {
            const payload = JSON.parse(atob(tokenParts[1]));
            console.log("JWT Payload:", payload);
            console.log("Issuer (iss):", payload.iss);
            console.log("Audience (aud):", payload.aud);
            console.log("Subject (sub):", payload.sub);
          } catch (e) {
            console.error("JWTデコードエラー:", e);
          }
        }
        
        // アクセストークンを保存
        setAccessToken(data.access_token);
        //localStorage.setItem("access_token", data.access_token);
      } else {
        const errorData = await response.json();
        console.error(
          "トークン取得失敗:",
          response.status,
          response.statusText,
          errorData
        );
      }
    } catch (error) {
      console.error("エラー:", error);
    }
  };

  const handleApi1 = async () => {
    /*
    // Cookieからアクセストークンを取得
    const cookies = document.cookie.split(';').reduce((acc, cookie) => {
      const [key, value] = cookie.trim().split('=');
      acc[key] = value;
      return acc;
    }, {} as { [key: string]: string });
    
    const cookieAccessToken = cookies['access_token'];
    
    if (!cookieAccessToken) {
      console.error("Cookieにトークンが保存されていません。まずトークンを取得してください。");
      return;
    }


    console.log("送信するトークン:", cookieAccessToken.substring(0, 50) + "...");
    */
    
    try {
      const response = await fetch("/api/housing/basic", {
        method: "GET",
        credentials: "include", // Cookieを送信
        headers: {
          //'Authorization': `Bearer ${accessToken}`,
          'Content-Type': 'application/json',
        },
      });

      console.log("レスポンスステータス:", response.status);
      console.log("レスポンスヘッダー:", Object.fromEntries(response.headers.entries()));

      if (response.ok) {
        const data = await response.json();
        console.log("API呼び出し成功:", data);
      } else {
        const errorText = await response.text();
        console.error("API呼び出し失敗:", response.status, response.statusText);
        console.error("エラー詳細:", errorText);
      }
    } catch (error) {
      console.error("エラー:", error);
    }
  };

  const handleApi2 = async () => {
    /*
    // Cookieからアクセストークンを取得
    const cookies = document.cookie.split(';').reduce((acc, cookie) => {
      const [key, value] = cookie.trim().split('=');
      acc[key] = value;
      return acc;
    }, {} as { [key: string]: string });
    
    const cookieAccessToken = cookies['access_token'];
    
    if (!cookieAccessToken) {
      console.error("Cookieにトークンが保存されていません。まずトークンを取得してください。");
      return;
    }

    console.log("送信するトークン:", cookieAccessToken.substring(0, 50) + "...");
    */
    
    try {
      const response = await fetch("/api/housing/all/1", {
        method: "GET",
        credentials: "include", // Cookieを送信
        headers: {
          //'Authorization': `Bearer ${accessToken}`,
          'Content-Type': 'application/json',
        },
      });

      console.log("レスポンスステータス:", response.status);
      console.log("レスポンスヘッダー:", Object.fromEntries(response.headers.entries()));

      if (response.ok) {
        const data = await response.json();
        console.log("API呼び出し成功:", data);
      } else {
        const errorText = await response.text();
        console.error("API呼び出し失敗:", response.status, response.statusText);
        console.error("エラー詳細:", errorText);
      }
    } catch (error) {
      console.error("エラー:", error);
    }
  };

  return (
    <>
      <h1>ホーム画面</h1>
      <div className="card">
        <div style={{ marginBottom: '20px' }}>
          <p>トークン状態: {accessToken ? '取得済み' : '未取得'}</p>
          {accessToken && (
            <p style={{ fontSize: '12px', color: '#666', wordBreak: 'break-all' }}>
              トークン: {accessToken.substring(0, 50)}...
            </p>
          )}
        </div>
        <button onClick={handleLogin}>ログイン</button>
        <button onClick={handleGetToken}>トークン取得</button>
        <button onClick={handleApi1}>API1 呼び出し</button>
        <button onClick={handleApi2}>API2 呼び出し</button>
      </div>
    </>
  );
};

export default Home;
