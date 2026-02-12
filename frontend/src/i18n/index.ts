import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import LanguageDetector from 'i18next-browser-languagedetector';

import koTranslation from './locales/ko/translation.json';
import jaTranslation from './locales/ja/translation.json';
import enTranslation from './locales/en/translation.json';
import zhTranslation from './locales/zh/translation.json';

const resources = {
  ko: {
    translation: koTranslation,
  },
  ja: {
    translation: jaTranslation,
  },
  en: {
    translation: enTranslation,
  },
  zh: {
    translation: zhTranslation,
  },
};

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources,
    fallbackLng: 'ko', // 기본값: 한국어
    debug: false,
    
    detection: {
      // 언어 감지 순서
      order: ['localStorage', 'navigator', 'htmlTag', 'path', 'subdomain'],
      
      // 캐시 설정
      caches: ['localStorage'],
      
      // localStorage 키
      lookupLocalStorage: 'i18nextLng',
    },

    interpolation: {
      escapeValue: false, // React는 XSS 보호를 자동으로 처리
    },

    // 지원하는 언어 목록
    supportedLngs: ['ko', 'ja', 'en', 'zh'],
    
    // 언어가 감지되지 않을 때 사용
    nonExplicitSupportedLngs: true,
  });

export default i18n;

// 언어 변경 헬퍼 함수
export const changeLanguage = (lng: string) => {
  i18n.changeLanguage(lng);
};

// 현재 언어 가져오기
export const getCurrentLanguage = () => {
  return i18n.language;
};

// 지원하는 언어 목록
export const supportedLanguages = [
  { code: 'ko', name: '한국어', flag: '🇰🇷' },
  { code: 'ja', name: '日本語', flag: '🇯🇵' },
  { code: 'en', name: 'English', flag: '🇺🇸' },
  { code: 'zh', name: '中文', flag: '🇨🇳' },
];
