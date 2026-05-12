<template>
  <div>
    <TheTopNav class="top-nav-block" />
    <nuxt />
    <TheFooter />
    <TheIconToTop />
  </div>
</template>
<script>
import TheTopNav from "../components/layout/TheTopNav";
import TheFooter from "../components/layout/TheFooter";
import TheIconToTop from "../components/layout/TheIconToTop";
export default {
  components: {
    TheTopNav,
    TheFooter,
    TheIconToTop
  }
};
</script>
<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: "Helvetica Neue", Helvetica, Arial, sans-serif;
  font-size: 16px;
  letter-spacing: 0.02em;
  color: var(--text-main-color);
}
a,
a:hover,
a:active {
  text-decoration: none;
  outline: none;
  user-select: none;
}
.page-content {
  background: #f4f4f4b8;
  padding-top: 40px;
  padding-bottom: 40px;
  min-height: calc(100vh - var(--top-menu-desktop-height));
}
.page-background {
  background: url("../static/img/cooperate.jpg");
  background-repeat: no-repeat;
  background-size: 100% 100%;
  align-items: center;
  justify-content: center;
  display: flex;
}
.background-secondary {
  background: rgba(0, 0, 0, 0.6);
}
.no-padding {
  padding: 0!important;
}
.content-shadow {
  box-shadow: -6px 6px 6px 0px rgba(0, 0, 0, 0.4);
}
.block-wrapper {
  max-width: 1024px;
  max-width: 1080px;
  margin-left: auto;
  margin-right: auto;
  padding-left: var(--block-padding-x-axist);
  padding-right: var(--block-padding-x-axist);
}
.top-nav-block {
  background: var(--top-menu-bg);
}
:root {
  --primary-color: #f89700;
  --secondary-color: #0089ff;
  --text-main-color: #363636;
  --text-thin-color: #808080;
  --top-menu-bg: #2f4051;
  --top-menu-desktop-height: 60px;
  --top-menu-mobile-height: 54px;
  --block-padding-x-axist: 20px;
}
.text-thin-color {
  color: var(--text-thin-color);
}
button,
.btn {
  border: none;
  user-select: none;
  outline: none !important;
  cursor: pointer;
  transition: all ease-out 0.25s;
}
button:active,
.btn:active {
  transform: scale(0.96);
}
input {
  border: none;
}
input::placeholder {
  color: #ababab;
}
.choices .choices__input {
  padding: 12px 10px!important;
}
input:not(.choices__input):focus {
  outline: none;
}
.primary-color {
  color: var(--primary-color);
}
.primary-background {
  background: var(--primary-color);
}
.container {
  padding-top: 40px;
}
.no-wrap {
  white-space: nowrap;
}
.position-relative {
  position: relative;
}

html,
.c-app,
.custom-scroll,
.table-responsive,
.select2-results ul,
.choices__list--dropdown .choices__list {
  scrollbar-width: thin;
}

html::-webkit-scrollbar,
.custom-scroll::-webkit-scrollbar,
.table-responsive::-webkit-scrollbar,
.select2-results ul::-webkit-scrollbar,
.choices__list--dropdown .choices__list::-webkit-scrollbar {
  width: 4px;
  height: 4px;
  background-color: rgba(127, 127, 127, 0.2) !important;
}

html::-webkit-scrollbar-thumb {
  background-color: var(--primary-color);
}

.custom-scroll::-webkit-scrollbar-thumb,
.table-responsive::-webkit-scrollbar-thumb,
.select2-results ul::-webkit-scrollbar-thumb,
.choices__list--dropdown .choices__list::-webkit-scrollbar-thumb {
  background-color: rgba(127, 127, 127, 0.2) !important;
}

.custom-scroll::-webkit-scrollbar-track,
.table-responsive::-webkit-scrollbar-track,
.select2-results ul::-webkit-scrollbar-track,
.choices__list--dropdown .choices__list::-webkit-scrollbar-track {
  --webkit-box-shadow: inset 0 0 6px rgba(127, 127, 127, 0.2);
  background-color: white !important;
}

.checkbox-custom {
  position: relative;
  display: flex;
  height: 30px;
  align-items: center;
  padding-left: 1.75rem;
}
.checkbox-input-custom {
  position: absolute;
  z-index: -1;
  opacity: 0;
}
.checkbox-label-custom {
  cursor: pointer;
  user-select: none;
  line-height: 1;
}
.checkbox-label-custom::before {
  content: "";
  position: absolute;
  left: 0;
  top: 50%;
  width: 1rem;
  height: 1rem;
  transform: translateY(-50%);
  border-radius: 4px;
  background-color: #fff;
  border: 1px solid #adb5bd;
  cursor: pointer;
  transition: all 0.2s;
}
.checkbox-label-custom::after {
  content: "";
  position: absolute;
  left: 0.2rem;
  top: 0.6rem;
  width: 0.7rem;
  height: 0.7rem;
  border-radius: 4px;
  cursor: pointer;
  transition: all ease-out 0.2s;
}
.checkbox-input-custom:checked ~ .checkbox-label-custom::before {
  background-color: var(--primary-color);
  border-color: transparent;
}
.checkbox-input-custom:checked ~ .checkbox-label-custom::after {
  background-image: url("data:image/svg+xml;charset=utf-8,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 8 8'%3E%3Cpath fill='%23fff' d='M6.564.75l-3.59 3.612-1.538-1.55L0 4.26l2.974 2.99L8 2.193z'/%3E%3C/svg%3E");
}

.flex {
  display: flex;
}
.flex-align-center {
  align-items: center;
}
.display-none {
  display: none !important;
}

@media (max-width: 1024px) {
  .page-content {
    min-height: calc(100vh - var(--top-menu-mobile-height));
  }
}
@media (max-width: 768px) {
  .page-content {
    padding-top: 40px!important;
  }
  .page-background {
    align-items: flex-start;
  }
  .content-shadow {
    box-shadow: 6px 6px 6px 0px rgba(0, 0, 0, 0.4);
  }
}
</style>
