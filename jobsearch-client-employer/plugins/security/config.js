const roles = {
    admin : 'ROLE_ADMIN',
    finance : 'ROLE_FINANCE',
    user : 'ROLE_USER',
    customer : 'ROLE_CUSTOMER'
};

export default {
    roles: roles,
    authenSuccesUrlRedirect : function(hasAuthor) {
        if(hasAuthor(roles.admin)) {
            return '/system-management/managed-threads';
        } else if(hasAuthor(roles.user) || hasAuthor(roles.customer)) {
            return '/user-management/my-profile';
        } else return '/user-management/my-profile';
    },

    authorizationMapper : [
        {
            regex: /^\/test/,
            isAuthorized : function(hasAuthor) {
                return hasAuthor(roles.admin);
            }
        },
        {
            regex: /^\/statistics-management\/.*/,
            isAuthorized : function(hasAuthor) {
                return hasAuthor(roles.admin);
            }
        },
        {
            regex: /^\/user-management\/managed-users/,
            isAuthorized : function(hasAuthor) {
                return hasAuthor(roles.admin);
            }
        }
    ]
}
