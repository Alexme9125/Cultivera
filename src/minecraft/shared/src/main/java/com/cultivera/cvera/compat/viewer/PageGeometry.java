package com.cultivera.cvera.compat.viewer;

import com.cultivera.cvera.compat.viewer.RecipePages.Page;

/** Move the transfer arrow for the barrel's up to six inputs, at the same pitch as the wells. */
final class PageGeometry {
    private PageGeometry() {}

    static int arrowX(Page recipe) {
        int count = recipe.inputs().size() + recipe.drains().size();
        return Math.max(83, 4 + 19 * count);
    }

    static int outputX(Page recipe) {
        return Math.min(146, arrowX(recipe) + 31);
    }
}
