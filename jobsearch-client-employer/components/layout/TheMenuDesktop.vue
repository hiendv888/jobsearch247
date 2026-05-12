<template>
  <section class="top-menu-wrapper">
    <div class="block-wrapper top-menu top-align">
      <div class="logo" style="font-size:1.2em; color:#fff;">
        <span
          class="job-logo"
          style="color: var(--primary-color); font-weight: 500; letter-spacing: -.5px;
                 font-size: 1.5em; border: 2px solid var(--primary-color); padding: 2px 5px;"
          >Job</span
        >
        Search
      </div>
      <div class="top-nav-item-items">
        <div
          class="top-nav-item"
          v-for="item in items"
          :key="item.text"
          :class="{ active: item.to === currPath }"
        >
          <nuxt-link :to="item.to">{{ item.text }}</nuxt-link>
        </div>
      </div>
    </div>
  </section>
</template>
<script>
import nav from "./top_nav";
export default {
  data() {
    let itemsOnDesktop = nav.items.filter(item => !item.isOnlyMobile);
    return {
      items: itemsOnDesktop,
      currPath: "",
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
        this.currPath = this.normalizePath(newValue);
      }
    }
  }
};
</script>
<style scoped>
.top-align {
  margin: 0 auto;
}
.top-menu-wrapper {
  font-size: .9em;
}
.top-menu {
  display: flex;
  height: var(--top-menu-desktop-height);
  align-items: center;
  justify-content: center;
}
.top-content {
  margin-top: calc(75vh - 230px);
  color: #fff;
}
.top-nav-item-items {
  margin-left: auto;
  display: flex;
}
.top-nav-item-items .top-nav-item:not(:last-child) {
  margin-right: 20px;
}
.top-nav-item a {
  color: #fff;
  transition: all 0.2s;
}
.top-nav-item.active a {
  color: var(--primary-color);
}
</style>
