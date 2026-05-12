<template>
  <section class="top-menu-wrapper">
    <div class="popup-background" v-show="isShown" @click="isShown = false">
      &nbsp;
    </div>
    <div
      class="nav-menu-content-wrapper"
      :style="{ left: isShown ? '0' : '-160%' }"
    >
      <div class="nav-menu-content">
        <div class="top-nav-items">
          <div
            class="top-nav-item"
            v-for="item in items"
            :key="item.text"
            :class="{ active: item.to === currPath }"
          >
            <nuxt-link :to="item.to">{{ item.text }}</nuxt-link>
          </div>
        </div>
        <div class="nav-menu-bottom">
          <span class="copy-right text-thin-color"
            >© 2020 Công ty Yotel giữ toàn quyền</span
          >
        </div>
      </div>
    </div>
    <div class="top-menu">
      <div class="logo-icon">
        <a href="#/">
          <div class="logo" style="font-size:1.2em; transform: scale(.8); color:#fff;">
            <span
              class="job-logo"
              style="color: var(--primary-color); font-weight: 500; letter-spacing: -.5px;
                    font-size: 1.5em; border: 2px solid var(--primary-color); padding: 2px 5px;"
              >Job</span
            >
            Search
          </div>
        </a>
      </div>
      <div class="menu-icon-wrapper" @click="isShown = !isShown">
        <span>
          <span :class="[{ 'opened-close': isShown }, 'menu-icon']">
            <span class="menu-icon-bar"></span>
            <span class="menu-icon-bar"></span>
            <span class="menu-icon-bar"></span>
          </span>
        </span>
      </div>
    </div>
  </section>
</template>
<script>
import nav from "./top_nav";
export default {
  data() {
    let itemsOnMobile = nav.items.filter(item => !item.isOnlyDesktop);
    return {
      items: itemsOnMobile,
      currPath: "",
      isShown: false
    };
  },
  methods: {
    normalizePath(path) {
      if (path === "/") return path;
      let pathArr = path.split("/");
      let pathEnd = pathArr[pathArr.length - 1];
      if (pathEnd === "" || pathEnd === "/" || pathEnd[0] === "#") {
        pathArr.pop();
      }
      return pathArr.join("/");
    }
  },
  created() {},
  mounted() {},
  watch: {
    "$route.path": {
      immediate: true,
      handler: function(newValue) {
        this.isShown = false;
        this.currPath = this.normalizePath(newValue);
      }
    }
  }
};
</script>
<style scoped>
.popup-background {
  background: #0000005c;
  opacity: 0.7;
  width: 100%;
  height: 100%;
  z-index: 99999;
  position: fixed;
  top: 0;
  left: 0;
}
.nav-menu-content-wrapper {
  position: fixed;
  background: white;
  top: 0;
  bottom: 0;
  transition: left ease-out 0.5s;
  z-index: 99999;
  width: 77%;
  display: block;
}
.nav-menu-content-wrapper.display-none {
  left: -160%;
  display: none;
}
.nav-menu-content {
  height: 100%;
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  box-sizing: border-box;
  padding: 20px 20px 10px 20px;
  overflow-y: auto;
}
.top-menu {
  display: flex;
  align-items: center;
  height: var(--top-menu-mobile-height);
  box-shadow: 1px 3px 4px 0 rgba(0, 0, 0, 0.11);
}
.top-nav-item {
  margin-bottom: 10px;
  padding-bottom: 10px;
  font-size: .9em;
  font-weight: 500;
  line-height: 1.5;
  border-bottom: 1px dotted #e3e3e3;
}
.top-nav-item a {
  color: var(--text-thin-color);
  transition: all .2s;
}
.top-nav-item.active a {
  color: var(--primary-color);
}
.copy-right {
  font-size: .8em;
}
.menu-icon {
  display: inline-block;
}
.menu-icon .menu-icon-bar:last-child {
  margin-bottom: 0;
}
.menu-icon-wrapper {
  margin-left: auto;
  padding: 12px 7px 7px 7px;
  margin-right: 13px;
}
.menu-icon .menu-icon-bar {
  display: inline-block;
  width: 100%;
  height: 2px;
  width: 20px;
  background: #fff;
  border-radius: 1px;
  display: block;
  margin-bottom: 5px;
  transition: -webkit-transform 0.3s;
  transition: transform 0.3s;
  transition: transform 0.3s, -webkit-transform 0.3s;
  /* this is only to deal with aliasing issues in some browsers */
  -webkit-backface-visibility: hidden;
  backface-visibility: hidden;
  -webkit-transform-style: preserve-3d;
  transform-style: preserve-3d;
  -webkit-perspective: 1000;
  perspective: 1000;
}
.menu-icon .menu-icon-bar:last-child {
  margin-bottom: 0;
}
.menu-icon .menu-icon-bar:nth-child(2) {
  transition: background-color 0.2s;
}
.menu-icon.opened-close .menu-icon-bar:first-child {
  -webkit-transform: translateY(7px) rotate(-45deg);
  transform: translateY(7px) rotate(-45deg);
}
.menu-icon.opened-close .menu-icon-bar:nth-child(2) {
  background-color: transparent;
}
.menu-icon.opened-close .menu-icon-bar:last-child {
  -webkit-transform: translateY(-7px) rotate(45deg);
  transform: translateY(-7px) rotate(45deg);
}
.menu-icon.opened-expanded .menu-icon-bar:first-child {
  -webkit-transform: translateY(-4px);
  transform: translateY(-4px);
}
.menu-icon.opened-expanded .menu-icon-bar:last-child {
  -webkit-transform: translateY(4px);
  transform: translateY(4px);
}
.logo-img-menu {
  height: 17px;
  margin-top: 15px;
  margin-bottom: 5px;
}
.logo-icon {
  margin-left: 5px;
}
.logo-img {
  height: 17px;
}
</style>
