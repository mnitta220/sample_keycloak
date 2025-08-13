import React, { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useSelector, useDispatch } from "react-redux";
import type { RootState } from "../store/store";
import { logout } from "../store/authSlice";

const Home: React.FC = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { isLoggedIn } = useSelector(
    (state: RootState) => state.auth
  );

  useEffect(() => {
    // ログイン状態がfalseの場合はログイン画面に遷移
    if (!isLoggedIn) {
      navigate("/login");
    }
  }, [isLoggedIn, navigate]);

  const handleLogout = () => {
    dispatch(logout());
    navigate("/login");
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
          "Content-Type": "application/json",
        },
      });

      console.log("レスポンスステータス:", response.status);
      console.log(
        "レスポンスヘッダー:",
        Object.fromEntries(response.headers.entries())
      );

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
          "Content-Type": "application/json",
        },
      });

      console.log("レスポンスステータス:", response.status);
      console.log(
        "レスポンスヘッダー:",
        Object.fromEntries(response.headers.entries())
      );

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
        <button onClick={handleLogout}>ログアウト</button>
        <button onClick={handleApi1}>API1 呼び出し</button>
        <button onClick={handleApi2}>API2 呼び出し</button>
      </div>
    </>
  );
};

export default Home;
