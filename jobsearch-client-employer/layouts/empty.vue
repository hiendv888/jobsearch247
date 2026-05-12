<template>
  <div>    
    <nuxt />
    <TheFooter />
    <TheIconToTop />
  </div>
</template>
<script>
import TheFooter from "../components/layout/TheFooter";
import TheIconToTop from "../components/layout/TheIconToTop";
export default {
  components: {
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
  background: rgba(0, 0, 0, .6);
}
.content-shadow {
 box-shadow: -6px 6px 6px 0px rgba(0, 0, 0, 0.4);
}
.block-wrapper {
  max-width: 1024px;
  max-width: 1080px;
  margin-left: auto;
  margin-right: auto;
}
:root {
  --primary-color: #f89700;
  --secondary-color: #0089ff;
  --text-main-color: #363636;
  --text-thin-color: gray;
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
.choices__list--dropdown .choices__list::-webkit-scrollbar{
  width: 4px;
  height: 4px;
  background-color: rgba(127, 127, 127, 0.2) !important;
}

html::-webkit-scrollbar-thumb {
  background-color: var(--primary-color);
}

.custom-scroll::-webkit-scrollbar-thumb,
.table-responsive::-webkit-scrollbar-thumb,
.select2-results ul::-webkit-scrollbar-thumb ,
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

.flex {
  display: flex;
}
.flex-align-center {
  align-items: center;
}
@media (max-width: 768px) {
  .content-shadow {
    box-shadow: 6px 6px 6px 0px rgba(0, 0, 0, 0.4);
  }
}
</style>