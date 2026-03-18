import React, {useState} from 'react';
import ItemModal from './ItemModal';
import type {MenuItem} from '../../types/MenuItem';
import '../layout/AddItem.css';

interface Props {
    onAdd: (item: Omit<MenuItem, 'id'>) => void;
}

const AddItem: React.FC<Props> = ({onAdd}) => {
    const [show, setShow] = useState(false);

    return (<>
            {/* Add Item Button */}
            <button
                className="btn btn-primary add-item-btn"
                onClick={() => setShow(true)}
            >
                Add Item
            </button>

            {/* Modal in Add mode */}
            <ItemModal
                show={show}
                onHide={() => setShow(false)}
                onSave={onAdd} // Add mode: item without id
            />
        </>);
};

export default AddItem;